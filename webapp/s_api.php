<?php
/*
 * Scorika JSON API
 * Database schema: scorikai.sql
 * This file is loaded by index.php after db.php and auth.php.
 */
if (!defined('S_BOOT')) {
    http_response_code(403);
    exit;
}

$Page = isset($_REQUEST['p']) ? strtolower((string)$_REQUEST['p']) : '';
$QJS = isset($_REQUEST['_qjs']) ? (string)$_REQUEST['_qjs'] : '';
$Q = isset($_REQUEST['q']) ? trim((string)$_REQUEST['q']) : '';
$Q1 = isset($_REQUEST['q1']) ? trim((string)$_REQUEST['q1']) : '';
$IDHM = 11210700;

/* Resolve pretty URLs when the hosting rewrite does not populate p/q1. */
if ($Page === '') {
    $requestPath = parse_url(isset($_SERVER['REQUEST_URI']) ? $_SERVER['REQUEST_URI'] : '/', PHP_URL_PATH);
    $segments = explode('/', trim((string)$requestPath, '/'));
    if (!empty($segments[0])) {
        $Page = strtolower(rawurldecode($segments[0]));
    }
    if ($Q1 === '' && isset($segments[1])) {
        $Q1 = rawurldecode($segments[1]);
    }
}

/* A readable slug may follow the numeric ID in detail URLs. */
if (($Page === 'book' || $Page === 'song' || $Page === 'author') && strpos($Q1, '/') !== false) {
    $Q1 = explode('/', trim($Q1, '/'), 2)[0];
}

function S_json_response($payload, $status = 200) {
    http_response_code($status);
    header('Content-Type: application/json; charset=utf-8');
    header('Cache-Control: public, max-age=300');
    echo json_encode($payload, JSON_UNESCAPED_UNICODE | JSON_UNESCAPED_SLASHES);
    exit;
}

function S_decode_data($raw) {
    if (!is_string($raw) || $raw === '') return [];
    $decoded = json_decode($raw, true);
    return is_array($decoded) ? $decoded : [];
}

function S_slug($value) {
    $value = trim((string)$value);
    $value = strtolower($value);
    $value = preg_replace('/[^a-z0-9]+/i', '_', $value);
    return trim($value, '_');
}

function S_names($data, $fallback) {
    $names = isset($data['names']) && is_array($data['names']) ? $data['names'] : [];
    $en = isset($names['en']) && $names['en'] !== '' ? $names['en'] : $fallback;
    $fa = isset($names['fa']) ? $names['fa'] : '';
    return [$en, $fa];
}

function S_book_summary($row, $idOffset, $conn) {
    $data = S_decode_data($row['book_data']);
    list($name, $nameFa) = S_names($data, $row['book_name']);
    $thumbs = isset($data['tmb']) && is_array($data['tmb']) ? array_values($data['tmb']) : [];
    $item = [
        'id' => (int)$row['id_book'] + $idOffset,
        'url' => S_slug($name),
        'name' => $name,
        'name_fa' => $nameFa,
        'thumb' => isset($thumbs[0]) ? $thumbs[0] : null,
        'pic' => $thumbs,
        'data' => $data
    ];
    if ((int)$row['book_act'] === 2) $item['top'] = true;
    $item['author'] = [];
    $stmt = $conn->prepare(
        "SELECT a.id_author, a.author_name, a.author_data, a.author_act
         FROM book2author ba
         INNER JOIN author a ON a.id_author = ba.id_author
         WHERE ba.id_book = ? AND a.author_act <> 0
         ORDER BY a.id_author ASC"
    );
    if ($stmt) {
        $rawId = (int)$row['id_book'];
        $stmt->bind_param('i', $rawId);
        if ($stmt->execute()) {
            $result = $stmt->get_result();
            while ($authorRow = $result->fetch_assoc()) $item['author'][] = S_author_summary($authorRow, $idOffset);
        }
        $stmt->close();
    }
    return $item;
}

function S_song_summary($row, $idOffset) {
    $data = S_decode_data($row['song_data']);
    list($name, $nameFa) = S_names($data, $row['song_name']);
    $xml = isset($data['xml']) && is_array($data['xml']) ? array_values($data['xml']) : [];
    $lrc = isset($data['lrc']) && is_array($data['lrc']) ? array_values($data['lrc']) : [];
    $ins = isset($data['ins']) && is_array($data['ins']) ? array_values($data['ins']) : [];
    return [
        'id' => (int)$row['id_song'] + $idOffset,
        'url' => S_slug($name),
        'name' => $name,
        'name_fa' => $nameFa,
        'xml' => isset($xml[0]) ? $xml[0] : '',
        'xmls' => $xml,
        'lrc' => $lrc,
        'ins' => $ins,
        'thumb' => isset($data['tmb'][0]) ? $data['tmb'][0] : null,
        'data' => $data,
        'pic' => isset($data['tmb']) && is_array($data['tmb']) ? array_values($data['tmb']) : []
    ];
}

function S_author_summary($row, $idOffset) {
    $data = S_decode_data($row['author_data']);
    list($name, $nameFa) = S_names($data, $row['author_name']);
    $thumbs = isset($data['tmb']) && is_array($data['tmb']) ? array_values($data['tmb']) : [];
    return [
        'id' => (int)$row['id_author'] + $idOffset,
        'url' => S_slug($name),
        'name' => $name,
        'name_fa' => $nameFa,
        'thumb' => isset($thumbs[0]) ? $thumbs[0] : null,
        'pic' => $thumbs,
        'data' => $data
    ];
}

function S_get_author($conn, $idOffset, $authorId = null) {
    if ($authorId !== null) {
        $stmt = $conn->prepare("SELECT id_author, author_name, author_data, author_act FROM author WHERE id_author = ? AND author_act <> 0 LIMIT 1");
        if (!$stmt) return [];
        $stmt->bind_param('i', $authorId);
    } else {
        $stmt = $conn->prepare("SELECT id_author, author_name, author_data, author_act FROM author WHERE author_act <> 0 ORDER BY id_author ASC");
        if (!$stmt) return [];
    }
    if (!$stmt->execute()) { $stmt->close(); return []; }
    $result = $stmt->get_result();
    $rows = [];
    while ($row = $result->fetch_assoc()) $rows[] = $row;
    $stmt->close();

    $output = [];
    if ($authorId === null) {
        foreach ($rows as $row) $output[] = S_author_summary($row, $idOffset);
        return $output;
    }
    foreach ($rows as $row) {
        $author = S_author_summary($row, $idOffset);
        $author['book'] = [];
        $author['song'] = [];
        $stmtBooks = $conn->prepare(
            "SELECT b.id_book, b.book_name, b.book_data, b.book_act
             FROM book2author ba
             INNER JOIN book b ON b.id_book = ba.id_book
             WHERE ba.id_author = ? AND b.book_act <> 0
             ORDER BY b.id_book ASC"
        );
        if ($stmtBooks) {
            $rawId = (int)$row['id_author'];
            $stmtBooks->bind_param('i', $rawId);
            if ($stmtBooks->execute()) {
                $bookResult = $stmtBooks->get_result();
                while ($bookRow = $bookResult->fetch_assoc()) {
                    $book = S_book_summary($bookRow, $idOffset, $conn);
                    unset($book['thumb'], $book['pic'], $book['author']);
                    $author['book'][] = $book;
                }
            }
            $stmtBooks->close();
        }
        $songSeen = [];
        foreach ($author['book'] as $book) {
            $stmtSongs = $conn->prepare(
                "SELECT s.id_song, s.song_name, s.song_data, s.song_act
                 FROM book2song bs
                 INNER JOIN song s ON s.id_song = bs.id_song
                 WHERE bs.id_book = ? AND s.song_act <> 0
                 ORDER BY bs.trk_num ASC, s.id_song ASC"
            );
            if ($stmtSongs) {
                $rawBookId = (int)$book['id'] - $idOffset;
                $stmtSongs->bind_param('i', $rawBookId);
                if ($stmtSongs->execute()) {
                    $songResult = $stmtSongs->get_result();
                    while ($songRow = $songResult->fetch_assoc()) {
                        $songId = (int)$songRow['id_song'];
                        if (isset($songSeen[$songId])) continue;
                        $songSeen[$songId] = true;
                        $song = S_song_summary($songRow, $idOffset);
                        unset($song['xml'], $song['xmls'], $song['lrc'], $song['ins'], $song['pic'], $song['data']);
                        $author['song'][] = $song;
                    }
                }
                $stmtSongs->close();
            }
        }
        $author['book'] = array_values($author['book']);
        $author['song'] = array_values($author['song']);
        $output[] = $author;
    }
    return $output;
}

function S_get_books($conn, $idOffset, $bookId = null) {
    $items = [];
    if ($bookId !== null) {
        $stmt = $conn->prepare("SELECT id_book, book_name, book_data, book_act FROM book WHERE id_book = ? AND book_act <> 0 LIMIT 1");
        if (!$stmt) return [];
        $stmt->bind_param('i', $bookId);
    } else {
        $stmt = $conn->prepare("SELECT id_book, book_name, book_data, book_act FROM book WHERE book_act <> 0 ORDER BY id_book ASC");
        if (!$stmt) return [];
    }
    if (!$stmt->execute()) { $stmt->close(); return []; }
    $result = $stmt->get_result();
    while ($row = $result->fetch_assoc()) $items[] = $row;
    $stmt->close();

    $output = [];
    foreach ($items as $row) {
        $book = S_book_summary($row, $idOffset, $conn);

        // Library cards need only the Book record. The detail route owns its
        // ordered Song relation, avoiding a full nested catalog on /book/lib.
        if ($bookId !== null) {
            $book['song'] = [];
            $stmtSongs = $conn->prepare(
                "SELECT s.id_song, s.song_name, s.song_data, s.song_act
                 FROM book2song bs
                 INNER JOIN song s ON s.id_song = bs.id_song
                 WHERE bs.id_book = ? AND s.song_act <> 0
                 ORDER BY bs.trk_num ASC, s.id_song ASC"
            );
            if ($stmtSongs) {
                $rawBookId = (int)$row['id_book'];
                $stmtSongs->bind_param('i', $rawBookId);
                if ($stmtSongs->execute()) {
                    $songResult = $stmtSongs->get_result();
                    while ($songRow = $songResult->fetch_assoc()) {
                        $song = S_song_summary($songRow, $idOffset);
                        unset($song['xml'], $song['xmls'], $song['lrc'], $song['ins'], $song['pic'], $song['data']);
                        $book['song'][] = $song;
                    }
                }
                $stmtSongs->close();
            }
        }
        $output[] = $book;
    }
    return $output;
}

function S_get_songs($conn, $idOffset) {
    $stmt = $conn->prepare("SELECT id_song, song_name, song_data, song_act FROM song WHERE song_act <> 0 ORDER BY id_song ASC");
    if (!$stmt) return [];
    if (!$stmt->execute()) { $stmt->close(); return []; }
    $result = $stmt->get_result();
    $items = [];
    while ($row = $result->fetch_assoc()) {
        $song = S_song_summary($row, $idOffset);
        unset($song['xml'], $song['xmls'], $song['lrc'], $song['ins'], $song['pic'], $song['data']);
        $items[] = $song;
    }
    $stmt->close();
    return $items;
}

function S_get_song($conn, $idOffset, $songId) {
    $stmt = $conn->prepare("SELECT id_song, song_name, song_data, song_act FROM song WHERE id_song = ? AND song_act <> 0 LIMIT 1");
    if (!$stmt) return [];
    $stmt->bind_param('i', $songId);
    if (!$stmt->execute()) { $stmt->close(); return []; }
    $result = $stmt->get_result();
    $row = $result->fetch_assoc();
    $stmt->close();
    if (!$row) return [];

    $song = S_song_summary($row, $idOffset);
    $stmtBooks = $conn->prepare(
        "SELECT b.id_book, b.book_name, b.book_data, b.book_act
         FROM book2song bs
         INNER JOIN book b ON b.id_book = bs.id_book
         WHERE bs.id_song = ? AND b.book_act <> 0
         ORDER BY b.id_book ASC"
    );
    $song['book'] = [];
    if ($stmtBooks) {
        $stmtBooks->bind_param('i', $songId);
        if ($stmtBooks->execute()) {
            $bookResult = $stmtBooks->get_result();
            while ($bookRow = $bookResult->fetch_assoc()) {
                $book = S_book_summary($bookRow, $idOffset, $conn);
                unset($book['thumb'], $book['pic'], $book['author']);
                $song['book'][] = $book;
            }
        }
        $stmtBooks->close();
    }

    $song['author'] = [];
    $stmtAuthors = $conn->prepare(
        "SELECT DISTINCT a.id_author, a.author_name, a.author_data, a.author_act
         FROM book2song bs
         INNER JOIN book2author ba ON ba.id_book = bs.id_book
         INNER JOIN author a ON a.id_author = ba.id_author
         WHERE bs.id_song = ? AND a.author_act <> 0
         ORDER BY a.id_author ASC"
    );
    if ($stmtAuthors) {
        $stmtAuthors->bind_param('i', $songId);
        if ($stmtAuthors->execute()) {
            $authorResult = $stmtAuthors->get_result();
            while ($authorRow = $authorResult->fetch_assoc()) {
                $song['author'][] = S_author_summary($authorRow, $idOffset);
            }
        }
        $stmtAuthors->close();
    }
    return [$song];
}

/* Instrument catalog: JSON stored in midi_instrument.data is returned as an object. */
if ($QJS === 'ins') {
    if (!isset($conn) || !($conn instanceof mysqli)) {
        S_json_response(['error' => 'database_unavailable'], 503);
    }
    $result = $conn->query(
        "SELECT id_instrument, slug, name, data
         FROM midi_instrument
         ORDER BY id_instrument ASC"
    );
    if (!$result) S_json_response(['error' => 'instrument_query_failed'], 500);

    $instruments = [];
    while ($row = $result->fetch_assoc()) {
        $data = S_decode_data($row['data']);
        $instruments[] = [
            'id' => (int)$row['id_instrument'],
            'slug' => $row['slug'],
            'name' => $row['name'],
            'data' => $data
        ];
    }
    $result->free();
    S_json_response(['ins' => $instruments]);
}

/* The remaining JSON routes use the current book/song schema. */
if ($QJS === 'ep') {
    if (!isset($conn) || !($conn instanceof mysqli)) {
        S_json_response(['error' => 'database_unavailable'], 503);
    }

    if ($Page === 'book') {
        if ($Q1 === '' || $Q1 === 'lib' || $Q1 === 'resq') {
            S_json_response(S_get_books($conn, $IDHM));
        }
        if (ctype_digit($Q1)) {
            $items = S_get_books($conn, $IDHM, ((int)$Q1) - $IDHM);
            S_json_response(isset($items[0]) ? ['book' => $items[0]] : []);
        }
        S_json_response([]);
    }

    if ($Page === 'song') {
        if ($Q1 === '' || $Q1 === 'lib' || $Q1 === 'resq') S_json_response(S_get_songs($conn, $IDHM));
        if (ctype_digit($Q1)) {
            $items = S_get_song($conn, $IDHM, ((int)$Q1) - $IDHM);
            S_json_response(isset($items[0]) ? ['song' => $items[0]] : []);
        }
        S_json_response([]);
    }

    if ($Page === 'author') {
        if ($Q1 === '' || $Q1 === 'lib' || $Q1 === 'resq') {
            S_json_response(S_get_author($conn, $IDHM));
        }
        if (ctype_digit($Q1)) {
            $items = S_get_author($conn, $IDHM, ((int)$Q1) - $IDHM);
            S_json_response(isset($items[0]) ? ['author' => $items[0]] : []);
        }
        S_json_response([]);
    }

    if ($Page === 'search') {
        $term = $Q1 !== '' ? $Q1 : $Q;
        if ($term === '') S_json_response([]);
        $like = '%' . $term . '%';
        $stmt = $conn->prepare(
            "SELECT id_book, book_name, book_data, book_act
             FROM book
             WHERE book_act <> 0
               AND (book_name LIKE ?
                    OR JSON_UNQUOTE(JSON_EXTRACT(book_data, '$.names.en')) LIKE ?
                    OR JSON_UNQUOTE(JSON_EXTRACT(book_data, '$.names.fa')) LIKE ?)
             ORDER BY book_act DESC, id_book ASC
             LIMIT 50"
        );
        if (!$stmt) S_json_response(['error' => 'search_query_failed'], 500);
        $stmt->bind_param('sss', $like, $like, $like);
        if (!$stmt->execute()) { $stmt->close(); S_json_response(['error' => 'search_query_failed'], 500); }
        $result = $stmt->get_result();
        $items = [];
        while ($row = $result->fetch_assoc()) $items[] = S_book_summary($row, $IDHM, $conn);
        $stmt->close();
        S_json_response($items);
    }
}

/* Non-JSON page requests continue into the HTML shell in index.php. */
