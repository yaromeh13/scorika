#!/usr/bin/env python3
"""
Local Android SDK repository reverse proxy.

- Serves Google's live Android SDK repository metadata.
- Rewrites archive URLs to local /myket/<filename> endpoints when the
  filename exists in the Scorika sdk-archives.csv mirror index.
- Streams those archives from maven.myket.ir.
- Leaves non-mirrored Google archives on the official Google host.
- Binds only to 127.0.0.1.
"""
from __future__ import annotations

import argparse
import csv
import logging
import os
import re
import sys
import urllib.error
import urllib.parse
import urllib.request
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path

GOOGLE_BASE = "https://dl.google.com/android/repository/"
CSV_URL = "https://raw.githubusercontent.com/yaromeh13/scorika/main/sdk-archives.csv"
USER_AGENT = "Scorika-Android-SDK-Myket-Proxy/1.0"
URL_TAG_RE = re.compile(r"(<url(?:\s[^>]*)?>)(.*?)(</url>)", re.IGNORECASE | re.DOTALL)


def load_mirror_index(csv_path: Path) -> dict[str, str]:
    result: dict[str, str] = {}
    if not csv_path.is_file():
        raise FileNotFoundError(f"CSV file not found: {csv_path}")
    with csv_path.open("r", encoding="utf-8-sig", newline="") as f:
        reader = csv.DictReader(f)
        required = {"archive_url"}
        if not required.issubset(reader.fieldnames or []):
            raise ValueError("CSV must contain an archive_url column")
        for row in reader:
            archive_url = (row.get("archive_url") or "").strip()
            if not archive_url:
                continue
            filename = Path(urllib.parse.urlparse(archive_url).path).name
            if not filename:
                continue
            previous = result.get(filename)
            if previous and previous != archive_url:
                # A basename collision is unsafe to rewrite automatically.
                result.pop(filename, None)
                result[f"__ambiguous__{filename}"] = ""
            elif f"__ambiguous__{filename}" not in result:
                result[filename] = archive_url
    return result


def fetch_bytes(url: str) -> tuple[bytes, str]:
    req = urllib.request.Request(url, headers={"User-Agent": USER_AGENT})
    with urllib.request.urlopen(req, timeout=90) as response:
        return response.read(), response.headers.get("Content-Type", "application/octet-stream")


class ProxyHandler(BaseHTTPRequestHandler):
    mirror_index: dict[str, str] = {}
    log = logging.getLogger("sdkproxy")

    def do_GET(self):
        path = urllib.parse.urlsplit(self.path).path
        if path.startswith("/myket/"):
            filename = urllib.parse.unquote(path[len("/myket/"):]).split("/")[-1]
            upstream = self.mirror_index.get(filename)
            if not upstream:
                self.send_error(404, "Archive is not present in the Myket CSV index")
                return
            self.stream_upstream(upstream)
            return

        if path in ("/health", "/"):
            body = (
                "Scorika Android SDK Myket proxy is running.\n"
                "SDK repository metadata is proxied from Google.\n"
            ).encode("utf-8")
            self.send_response(200)
            self.send_header("Content-Type", "text/plain; charset=utf-8")
            self.send_header("Content-Length", str(len(body)))
            self.end_headers()
            self.wfile.write(body)
            return

        # SDK Manager asks for repository*.xml, repository.xml and addons_list*.xml.
        # All other relative archive URLs are safely passed through to Google's repo.
        upstream = GOOGLE_BASE + path.lstrip("/")
        try:
            data, content_type = fetch_bytes(upstream)
            if path.lower().endswith(".xml"):
                text = data.decode("utf-8", errors="replace")

                def rewrite(match):
                    raw = match.group(2).strip()
                    parsed = urllib.parse.urlparse(raw)
                    filename = Path(parsed.path).name
                    if filename and filename in self.mirror_index:
                        local_url = f"http://127.0.0.1:{self.server.server_port}/myket/{urllib.parse.quote(filename)}"
                        return match.group(1) + local_url + match.group(3)
                    return match.group(0)

                text = URL_TAG_RE.sub(rewrite, text)
                data = text.encode("utf-8")
                content_type = "application/xml; charset=utf-8"

            self.send_response(200)
            self.send_header("Content-Type", content_type)
            self.send_header("Content-Length", str(len(data)))
            self.send_header("Cache-Control", "no-store")
            self.end_headers()
            self.wfile.write(data)
        except urllib.error.HTTPError as e:
            self.send_error(e.code, f"Upstream Google repository returned HTTP {e.code}")
        except Exception as e:
            self.log.exception("Proxy request failed for %s", upstream)
            self.send_error(502, f"Upstream request failed: {e}")

    def stream_upstream(self, url: str):
        try:
            req = urllib.request.Request(url, headers={"User-Agent": USER_AGENT})
            with urllib.request.urlopen(req, timeout=120) as response:
                self.send_response(response.status)
                self.send_header("Content-Type", response.headers.get("Content-Type", "application/zip"))
                length = response.headers.get("Content-Length")
                if length:
                    self.send_header("Content-Length", length)
                self.send_header("Cache-Control", "no-store")
                self.end_headers()
                while True:
                    chunk = response.read(1024 * 1024)
                    if not chunk:
                        break
                    self.wfile.write(chunk)
        except urllib.error.HTTPError as e:
            self.send_error(e.code, f"Myket returned HTTP {e.code}")
        except (BrokenPipeError, ConnectionResetError):
            self.log.info("Client closed archive stream: %s", url)
        except Exception as e:
            self.log.exception("Myket archive proxy failed: %s", url)
            try:
                self.send_error(502, f"Myket request failed: {e}")
            except Exception:
                pass

    def log_message(self, fmt, *args):
        self.log.info("%s - %s", self.address_string(), fmt % args)


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--csv", default=str(Path(__file__).with_name("sdk-archives.csv")))
    parser.add_argument("--host", default="127.0.0.1")
    parser.add_argument("--port", type=int, default=8765)
    args = parser.parse_args()

    logging.basicConfig(
        level=logging.INFO,
        format="%(asctime)s %(levelname)s %(message)s",
        handlers=[logging.StreamHandler(sys.stdout)],
    )
    index = load_mirror_index(Path(args.csv))
    ProxyHandler.mirror_index = index
    ambiguous = sum(1 for k in index if k.startswith("__ambiguous__"))
    logging.info("Loaded %d Myket archive filenames (%d ambiguous names skipped)", len(index) - ambiguous, ambiguous)

    server = ThreadingHTTPServer((args.host, args.port), ProxyHandler)
    logging.info("Listening at http://%s:%d/", args.host, args.port)
    logging.info("SDK_TEST_BASE_URL must be http://%s:%d/ (trailing slash required)", args.host, args.port)
    try:
        server.serve_forever()
    except KeyboardInterrupt:
        pass
    finally:
        server.server_close()


if __name__ == "__main__":
    main()
