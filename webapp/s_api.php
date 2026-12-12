<?php
/*
 * Scorika JSON API
 * Database schema: scorikai.sql
 * This file is loaded by index.php after db.php and auth.php.
 *
 * Maintenance rules:
 * - scorikai.sql is the canonical schema. Check it before changing SQL,
 *   relation queries, or the JSON stored in *_data columns.
 * - Keep the API field names and response envelopes aligned with the web
 *   client and the Android data layer. The API response is their shared
 *   data contract; do not make client-only assumptions here.
 * - Public item IDs use the fixed ID offset below. Convert to database IDs
 *   only when querying, and convert database IDs back before returning JSON.
 *
 * Content status contract (book_act, song_act, author_act):
 *   0 = inactive; excluded from public lists, details, and relations.
 *   1 = normal active content.
 *   2 = top content.
 *   3 = promoted content.
 * Keep these numeric values in sync with the clients. Do not replace them
 * with separate boolean flags or introduce a "lib" route.
 *
 * Main JSON routes (?_qjs=ep):
 *   /book/resq       all active books
 *   /book/top        books with act=2
 *   /book/promoted   books with act=3
 *   /book/{id}       one full book, including its ordered songs
 *   /song/resq       all active songs (summary records)
 *   /song/top        songs with act=2
 *   /song/promoted   songs with act=3
 *   /song/{id}       one full song, including related books/authors
 *   /author/resq     all active authors
 *   /author/top      authors with act=2
 *   /author/promoted authors with act=3
 *   /author/{id}     one full author, including related books/songs
 *   /search/{term}   unified search across active songs, books, and authors
 *   Response: {q, songs[], books[], authors[]}; up to 20 summaries per type.
 *
 * List pagination:
 *   Add ?page=1&per_page=20 to a resq/top/promoted list route.
 *   The API returns one extra summary row as a has-more sentinel; clients
 *   display only per_page rows and request the next page explicitly.
 *   Requests without page retain complete-list behavior for compatibility.
 *
 * User authentication (?_qjs=ual): direct login/registration, email verification, password reset,
 *   profile, refresh/logout, and device management. QR/TV pairing is not supported.
 * User account content (?_qjs=uac): favorites song=0/book=1/author=2; playback history song=0 only.
 *   Playlists and non-Scorika content types are intentionally unsupported.
 *
 * Instrument catalog (?_qjs=ins):
 *   Returns midi_instrument rows; the JSON in midi_instrument.data is
 *   decoded and exposed as the "data" object.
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
$PageNumber = isset($_REQUEST['page']) ? max(1, (int)$_REQUEST['page']) : null;
$PageSize = isset($_REQUEST['per_page']) ? min(50, max(1, (int)$_REQUEST['per_page'])) : 20;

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

/**
 * Send a JSON response and terminate the API request.
 * All JSON endpoints use this helper so status and response headers stay
 * consistent.
 */
function S_json_response($payload, $status = 200) {
    http_response_code($status);
    header('Content-Type: application/json; charset=utf-8');
    header('Cache-Control: public, max-age=300');
    echo json_encode($payload, JSON_UNESCAPED_UNICODE | JSON_UNESCAPED_SLASHES);
    exit;
}

/**
 * Decode a *_data JSON column into an associative PHP array.
 * Empty, invalid, or non-string values safely become an empty array.
 */
function S_decode_data($raw) {
    if (!is_string($raw) || $raw === '') return [];
    $decoded = json_decode($raw, true);
    return is_array($decoded) ? $decoded : [];
}

/**
 * Build the readable URL suffix used beside public numeric item IDs.
 * The slug is descriptive only; numeric IDs remain the lookup key.
 */
function S_slug($value) {
    $value = trim((string)$value);
    $value = strtolower($value);
    $value = preg_replace('/[^a-z0-9]+/i', '_', $value);
    return trim($value, '_');
}

/**
 * Read localized names from the "names" object in an item's data JSON.
 * Returns [English name, Persian name], with the database name as the
 * English fallback.
 */
function S_names($data, $fallback) {
    $names = isset($data['names']) && is_array($data['names']) ? $data['names'] : [];
    $en = isset($names['en']) && $names['en'] !== '' ? $names['en'] : $fallback;
    $fa = isset($names['fa']) ? $names['fa'] : '';
    return [$en, $fa];
}

/**
 * Convert a database book row into the public book-card shape.
 * The public ID is offset; metadata is read from book_data; active linked
 * authors are included as compact author summaries.
 */
function S_book_summary($row, $idOffset, $conn) {
    $data = S_decode_data($row['book_data']);
    $name = (string)$row['book_name'];
    $names = isset($data['names']) && is_array($data['names']) ? $data['names'] : [];
    $meta = ['act' => (int)$row['book_act']];
    if (!empty($data['des'])) $meta['des'] = (string)$data['des'];
    if (!empty($data['tmb'])) {
        $thumbs = is_array($data['tmb']) ? array_values($data['tmb']) : [$data['tmb']];
        if (!empty($thumbs[0])) $meta['tmb'] = $thumbs[0];
    }
    if (isset($data['ins']) && is_array($data['ins'])) $meta['ins'] = array_values(array_map('intval', $data['ins']));
    $item = ['id'=>(int)$row['id_book']+$idOffset, 'name'=>$name, 'url'=>S_slug($name), 'meta'=>$meta];
    if ($names) $item['names'] = $names;
    $item['authors'] = [];
    $stmt = $conn->prepare("SELECT a.id_author,a.author_name,a.author_data,a.author_act FROM book2author ba INNER JOIN author a ON a.id_author=ba.id_author WHERE ba.id_book=? AND a.author_act<>0 ORDER BY a.id_author ASC");
    if ($stmt) {
        $rawId=(int)$row['id_book']; $stmt->bind_param('i',$rawId);
        if ($stmt->execute()) { $result=$stmt->get_result(); while($authorRow=$result->fetch_assoc()) $item['authors'][]=S_author_summary($authorRow,$idOffset); }
        $stmt->close();
    }
    return $item;
}

/**
 * Convert a database song row into the public song shape.
 * Scorika has one playback content type: Song. XML, lyrics, instrument IDs
 * and localized names are preserved for the full song record.
 */
function S_song_summary($row, $idOffset) {
    $data=S_decode_data($row['song_data']); $name=(string)$row['song_name'];
    $names=isset($data['names'])&&is_array($data['names'])?$data['names']:[];
    $xml=isset($data['xml'])&&is_array($data['xml'])?array_values($data['xml']):[];
    $lrc=isset($data['lrc'])&&is_array($data['lrc'])?array_values($data['lrc']):[];
    $ins=isset($data['ins'])&&is_array($data['ins'])?array_values(array_map('intval',$data['ins'])):[];
    $meta=['act'=>(int)$row['song_act'],'type'=>'song'];
    if(!empty($data['des'])) $meta['des']=(string)$data['des'];
    if(!empty($data['dur'])) $meta['dur']=(int)$data['dur'];
    if(!empty($data['tmb'])) { $thumbs=is_array($data['tmb'])?array_values($data['tmb']):[$data['tmb']]; if(!empty($thumbs[0])) $meta['tmb']=$thumbs[0]; }
    $item=['id'=>(int)$row['id_song']+$idOffset,'name'=>$name,'url'=>S_slug($name),'meta'=>$meta,
        'xml'=>isset($xml[0])?$xml[0]:'','xmls'=>$xml,'lrc'=>$lrc,'ins'=>$ins];
    if($names) $item['names']=$names;
    return $item;
}

/**
 * Convert a database author row into the public author-card shape.
 * Media references and descriptive fields are read from author_data and
 * returned under meta; status is always exposed as numeric meta.act.
 */
function S_author_summary($row, $idOffset) {
    $data=S_decode_data($row['author_data']); $name=(string)$row['author_name'];
    $names=isset($data['names'])&&is_array($data['names'])?$data['names']:[];
    $meta=['act'=>(int)$row['author_act']];
    if(!empty($data['des'])) $meta['des']=(string)$data['des'];
    foreach(['tmb','tmv','cvr','art','ytm','ins','tlg'] as $key) if(isset($data[$key])&&$data[$key]!==''&&$data[$key]!==[]) $meta[$key]=$data[$key];
    if(!empty($data['gal'])) $meta['gal']=array_values((array)$data['gal']);
    $item=['id'=>(int)$row['id_author']+$idOffset,'name'=>$name,'url'=>S_slug($name),'meta'=>$meta];
    if($names) $item['names']=$names;
    return $item;
}

/**
 * Fetch active authors, or one author by database ID.
 * A list can be filtered by act=2 (top) or act=3 (promoted), and paged
 * with page/perPage. One extra row indicates whether another page exists.
 * Detail mode expands the author's active books and de-duplicated songs.
 */
function S_get_author($conn, $idOffset, $authorId = null, $actFilter = null, $page = null, $perPage = 20) {
    if($authorId!==null){$stmt=$conn->prepare("SELECT id_author,author_name,author_data,author_act FROM author WHERE id_author=? AND author_act<>0 LIMIT 1");if(!$stmt)return[];$stmt->bind_param('i',$authorId);}
    else{$actSql=($actFilter===2)?'author_act=2':(($actFilter===3)?'author_act=3':'author_act<>0');$sql="SELECT id_author,author_name,author_data,author_act FROM author WHERE $actSql ORDER BY id_author ASC";if($page!==null){$limit=max(1,(int)$perPage)+1;$offset=(max(1,(int)$page)-1)*max(1,(int)$perPage);$sql.=" LIMIT $limit OFFSET $offset";}$stmt=$conn->prepare($sql);if(!$stmt)return[];}
    if(!$stmt->execute()){$stmt->close();return[];}
    $result=$stmt->get_result();$rows=[];while($row=$result->fetch_assoc())$rows[]=$row;$stmt->close();
    $output=[];
    foreach($rows as $row){
        $author=S_author_summary($row,$idOffset);
        if($authorId!==null){
            $rawAuthorId=(int)$row['id_author'];$author['books']=[];$author['songs']=[];
            $stmtBooks=$conn->prepare("SELECT b.id_book,b.book_name,b.book_data,b.book_act FROM book2author ba INNER JOIN book b ON b.id_book=ba.id_book WHERE ba.id_author=? AND b.book_act<>0 ORDER BY b.id_book ASC");
            if($stmtBooks){$stmtBooks->bind_param('i',$rawAuthorId);if($stmtBooks->execute()){$br=$stmtBooks->get_result();while($bookRow=$br->fetch_assoc()){$book=S_book_summary($bookRow,$idOffset,$conn);unset($book['authors']);$author['books'][]=$book;}}$stmtBooks->close();}
            $seen=[];
            foreach($author['books'] as $book){
                $rawBookId=(int)$book['id']-$idOffset;
                $stmtSongs=$conn->prepare("SELECT s.id_song,s.song_name,s.song_data,s.song_act FROM book2song bs INNER JOIN song s ON s.id_song=bs.id_song WHERE bs.id_book=? AND s.song_act<>0 ORDER BY bs.trk_num ASC,s.id_song ASC");
                if(!$stmtSongs)continue;$stmtSongs->bind_param('i',$rawBookId);
                if($stmtSongs->execute()){$sr=$stmtSongs->get_result();while($songRow=$sr->fetch_assoc()){$sid=(int)$songRow['id_song'];if(isset($seen[$sid]))continue;$seen[$sid]=true;$song=S_song_summary($songRow,$idOffset);unset($song['xml'],$song['xmls'],$song['lrc'],$song['ins']);$author['songs'][]=$song;}}
                $stmtSongs->close();
            }
            $author['full']=true;
        }
        $output[]=$author;
    }
    return $output;
}

/**
 * Fetch active books, or one book by database ID.
 * List mode optionally filters top/promoted status and supports page/perPage.
 * Detail mode adds active songs ordered by book2song.trk_num, then song ID.
 */
function S_get_books($conn, $idOffset, $bookId = null, $actFilter = null, $page = null, $perPage = 20) {
    if($bookId!==null){$stmt=$conn->prepare("SELECT id_book,book_name,book_data,book_act FROM book WHERE id_book=? AND book_act<>0 LIMIT 1");if(!$stmt)return[];$stmt->bind_param('i',$bookId);}
    else{$actSql=($actFilter===2)?'book_act=2':(($actFilter===3)?'book_act=3':'book_act<>0');$sql="SELECT id_book,book_name,book_data,book_act FROM book WHERE $actSql ORDER BY id_book ASC";if($page!==null){$limit=max(1,(int)$perPage)+1;$offset=(max(1,(int)$page)-1)*max(1,(int)$perPage);$sql.=" LIMIT $limit OFFSET $offset";}$stmt=$conn->prepare($sql);if(!$stmt)return[];}
    if(!$stmt->execute()){$stmt->close();return[];}
    $result=$stmt->get_result();$rows=[];while($row=$result->fetch_assoc())$rows[]=$row;$stmt->close();
    $output=[];
    foreach($rows as $row){
        $book=S_book_summary($row,$idOffset,$conn);
        if($bookId!==null){
            $book['songs']=[];
            $stmtSongs=$conn->prepare("SELECT s.id_song,s.song_name,s.song_data,s.song_act FROM book2song bs INNER JOIN song s ON s.id_song=bs.id_song WHERE bs.id_book=? AND s.song_act<>0 ORDER BY bs.trk_num ASC,s.id_song ASC");
            if($stmtSongs){$rawBookId=(int)$row['id_book'];$stmtSongs->bind_param('i',$rawBookId);if($stmtSongs->execute()){$sr=$stmtSongs->get_result();while($songRow=$sr->fetch_assoc()){$song=S_song_summary($songRow,$idOffset);unset($song['xml'],$song['xmls'],$song['lrc'],$song['ins']);$book['songs'][]=$song;}}$stmtSongs->close();}
            $book['full']=true;
        }
        $output[]=$book;
    }
    return $output;
}

/**
 * Fetch active song summaries, optionally filtered to top/promoted status and
 * paged with page/perPage. Heavy score/lyric/instrument fields are omitted;
 * the detail endpoint returns the complete song payload.
 */
function S_get_songs($conn, $idOffset, $actFilter = null, $page = null, $perPage = 20) {
    $actSql = ($actFilter === 2) ? 'song_act=2' : (($actFilter === 3) ? 'song_act=3' : 'song_act<>0');
    $sql = "SELECT id_song, song_name, song_data, song_act FROM song WHERE $actSql ORDER BY id_song ASC";
    if ($page !== null) {
        $limit = max(1, (int)$perPage) + 1;
        $offset = (max(1, (int)$page) - 1) * max(1, (int)$perPage);
        $sql .= " LIMIT $limit OFFSET $offset";
    }
    $stmt = $conn->prepare($sql);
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

/**
 * Fetch one active song by database ID and expand its active book and
 * author relations. Related records remain summaries to avoid duplicating
 * the song's full XML/lyrics payload.
 */
function S_get_song($conn, $idOffset, $songId) {
    $stmt=$conn->prepare("SELECT id_song,song_name,song_data,song_act FROM song WHERE id_song=? AND song_act<>0 LIMIT 1");
    if(!$stmt)return[];$stmt->bind_param('i',$songId);if(!$stmt->execute()){$stmt->close();return[];}
    $result=$stmt->get_result();$row=$result->fetch_assoc();$stmt->close();if(!$row)return[];
    $song=S_song_summary($row,$idOffset);$song['books']=[];$song['authors']=[];
    $stmtBooks=$conn->prepare("SELECT b.id_book,b.book_name,b.book_data,b.book_act FROM book2song bs INNER JOIN book b ON b.id_book=bs.id_book WHERE bs.id_song=? AND b.book_act<>0 ORDER BY bs.trk_num ASC,b.id_book ASC");
    if($stmtBooks){$stmtBooks->bind_param('i',$songId);if($stmtBooks->execute()){$br=$stmtBooks->get_result();while($bookRow=$br->fetch_assoc()){$book=S_book_summary($bookRow,$idOffset,$conn);unset($book['authors']);$song['books'][]=$book;}}$stmtBooks->close();}
    $stmtAuthors=$conn->prepare("SELECT DISTINCT a.id_author,a.author_name,a.author_data,a.author_act FROM book2song bs INNER JOIN book2author ba ON ba.id_book=bs.id_book INNER JOIN author a ON a.id_author=ba.id_author WHERE bs.id_song=? AND a.author_act<>0 ORDER BY a.id_author ASC");
    if($stmtAuthors){$stmtAuthors->bind_param('i',$songId);if($stmtAuthors->execute()){$ar=$stmtAuthors->get_result();while($authorRow=$ar->fetch_assoc())$song['authors'][]=S_author_summary($authorRow,$idOffset);}$stmtAuthors->close();}
    $song['full']=true;
    return[$song];
}

/* Instrument catalog: JSON stored in midi_instrument.data is returned as an object. */
/*
 * Instrument catalog endpoint.
 * Instrument IDs are database IDs (no content-ID offset); clients should
 * persist/reference these IDs rather than relying on instrument names.
 */
/* SMTP credentials are read from server environment variables. */
$HA_SMTP = [
 'enabled'=>(bool)getenv('SCORIKA_SMTP_HOST'),'host'=>(string)getenv('SCORIKA_SMTP_HOST'),
 'port'=>(int)(getenv('SCORIKA_SMTP_PORT')?:587),'user'=>(string)getenv('SCORIKA_SMTP_USER'),
 'pass'=>(string)getenv('SCORIKA_SMTP_PASS'),'secure'=>(string)(getenv('SCORIKA_SMTP_SECURE')?:'tls'),
 'from'=>(string)(getenv('SCORIKA_SMTP_FROM')?:'noreply@scorika.ir'),'from_name'=>'Scorika','timeout'=>20
];
    function HA_RateLimit($bucket, $max = 8, $windowSec = 600) {
        $ip = isset($_SERVER['REMOTE_ADDR']) ? preg_replace('/[^0-9a-fA-F:\.]/', '', (string)$_SERVER['REMOTE_ADDR']) : '0';
        $dir = rtrim(sys_get_temp_dir(), DIRECTORY_SEPARATOR) . DIRECTORY_SEPARATOR . 'hm_rl';
        if (!is_dir($dir)) {
            @mkdir($dir, 0700, true);
        }
        $file = $dir . DIRECTORY_SEPARATOR . md5($bucket . '|' . $ip) . '.json';
        $now = time();
        $hits = [];
        if (is_file($file)) {
            $raw = @file_get_contents($file);
            $decoded = $raw ? json_decode($raw, true) : null;
            if (is_array($decoded)) {
                foreach ($decoded as $t) {
                    if (is_int($t) && ($now - $t) < $windowSec) $hits[] = $t;
                }
            }
        }
        if (count($hits) >= $max) {
            return false;
        }
        $hits[] = $now;
        @file_put_contents($file, json_encode($hits), LOCK_EX);
        return true;
    }

    function HA_SmtpRead($fp) {
        $data = '';
        while (!feof($fp)) {
            $line = fgets($fp, 515);
            if ($line === false) break;
            $data .= $line;
            if (isset($line[3]) && $line[3] === ' ') break;
        }
        return $data;
    }

    function HA_SmtpCmd($fp, $cmd, $expectPrefix) {
        if ($cmd !== null) {
            fwrite($fp, $cmd . "\r\n");
        }
        $resp = HA_SmtpRead($fp);
        if ($resp === '' || strpos($resp, (string)$expectPrefix) !== 0) {
            return false;
        }
        return $resp;
    }

    /** Send via SMTP AUTH LOGIN when configured; otherwise PHP mail(). */
    function HA_SendMail($to, $subject, $htmlBody, $textBody = '') {
        global $HA_SMTP;
        $to = trim((string)$to);
        if ($to === '' || !filter_var($to, FILTER_VALIDATE_EMAIL)) {
            return false;
        }
        $fromEmail = !empty($HA_SMTP['from']) ? $HA_SMTP['from'] : 'noreply@scorika.ir';
        $fromName  = !empty($HA_SMTP['from_name']) ? $HA_SMTP['from_name'] : 'Scorika';
        if ($textBody === '') {
            $textBody = trim(strip_tags(str_replace(['<br>', '<br/>', '<br />'], "\n", $htmlBody)));
        }

        $boundary = 'ha_' . md5(uniqid((string)mt_rand(), true));
        $encodedSubject = '=?UTF-8?B?' . base64_encode($subject) . '?=';
        $headers = [];
        $headers[] = 'MIME-Version: 1.0';
        $headers[] = 'From: ' . sprintf('%s <%s>', $fromName, $fromEmail);
        $headers[] = 'Reply-To: ' . $fromEmail;
        $headers[] = 'To: ' . $to;
        $headers[] = 'Subject: ' . $encodedSubject;
        $headers[] = 'Content-Type: multipart/alternative; boundary="' . $boundary . '"';
        $headers[] = 'X-Mailer: Scorika-Mail';

        $body  = "--{$boundary}\r\n";
        $body .= "Content-Type: text/plain; charset=UTF-8\r\n";
        $body .= "Content-Transfer-Encoding: base64\r\n\r\n";
        $body .= chunk_split(base64_encode($textBody)) . "\r\n";
        $body .= "--{$boundary}\r\n";
        $body .= "Content-Type: text/html; charset=UTF-8\r\n";
        $body .= "Content-Transfer-Encoding: base64\r\n\r\n";
        $body .= chunk_split(base64_encode($htmlBody)) . "\r\n";
        $body .= "--{$boundary}--\r\n";

        $useSmtp = !empty($HA_SMTP['enabled']) && !empty($HA_SMTP['host']);
        if ($useSmtp) {
            $host = (string)$HA_SMTP['host'];
            $port = (int)($HA_SMTP['port'] ?? 587);
            $secure = strtolower((string)($HA_SMTP['secure'] ?? 'tls'));
            $timeout = (int)($HA_SMTP['timeout'] ?? 20);
            $remote = ($secure === 'ssl' ? 'ssl://' : '') . $host . ':' . $port;
            $fp = @stream_socket_client($remote, $errno, $errstr, $timeout, STREAM_CLIENT_CONNECT);
            if ($fp) {
                stream_set_timeout($fp, $timeout);
                $ok = true;
                $ok = $ok && HA_SmtpCmd($fp, null, '220');
                $ok = $ok && HA_SmtpCmd($fp, 'EHLO scorika.ir', '250');
                if ($ok && $secure === 'tls') {
                    $ok = HA_SmtpCmd($fp, 'STARTTLS', '220');
                    if ($ok) {
                        $ok = @stream_socket_enable_crypto($fp, true, STREAM_CRYPTO_METHOD_TLS_CLIENT);
                        if ($ok) {
                            $ok = HA_SmtpCmd($fp, 'EHLO scorika.ir', '250') !== false;
                        }
                    }
                }
                $user = (string)($HA_SMTP['user'] ?? '');
                $pass = (string)($HA_SMTP['pass'] ?? '');
                if ($ok && $user !== '') {
                    $ok = HA_SmtpCmd($fp, 'AUTH LOGIN', '334');
                    $ok = $ok && HA_SmtpCmd($fp, base64_encode($user), '334');
                    $ok = $ok && HA_SmtpCmd($fp, base64_encode($pass), '235');
                }
                if ($ok) {
                    $ok = HA_SmtpCmd($fp, 'MAIL FROM:<' . $fromEmail . '>', '250');
                    $ok = $ok && HA_SmtpCmd($fp, 'RCPT TO:<' . $to . '>', '250');
                    $ok = $ok && HA_SmtpCmd($fp, 'DATA', '354');
                    if ($ok) {
                        $msg = implode("\r\n", $headers) . "\r\n\r\n" . $body . "\r\n.";
                        $ok = HA_SmtpCmd($fp, $msg, '250') !== false;
                    }
                }
                @HA_SmtpCmd($fp, 'QUIT', '221');
                fclose($fp);
                if ($ok) return true;
            }
            // fall through to mail() if SMTP failed
        }

        $mailHeaders = [];
        $mailHeaders[] = 'MIME-Version: 1.0';
        $mailHeaders[] = 'From: ' . sprintf('%s <%s>', $fromName, $fromEmail);
        $mailHeaders[] = 'Reply-To: ' . $fromEmail;
        $mailHeaders[] = 'Content-Type: multipart/alternative; boundary="' . $boundary . '"';
        $mailHeaders[] = 'X-Mailer: Scorika-Mail';
        return (bool)@mail($to, $encodedSubject, $body, implode("\r\n", $mailHeaders), '-f' . $fromEmail);
    }

    function HA_SendVerifyEmail($to, $token, $baseUrl = 'https://scorika.ir') {
        $baseUrl = rtrim((string)$baseUrl, '/');
        $link = $baseUrl . '/verify/' . rawurlencode($token);
        $subject = 'Verify your email — Scorika';
        $html = '<div style="font-family:Arial,Helvetica,sans-serif;line-height:1.6;color:#222">'
            . '<p>Hello,</p>'
            . '<p>Please verify your Scorika account by opening this link:</p>'
            . '<p><a href="' . htmlspecialchars($link, ENT_QUOTES, 'UTF-8') . '">'
            . htmlspecialchars($link, ENT_QUOTES, 'UTF-8') . '</a></p>'
            . '<p style="color:#666;font-size:13px">If you did not create this account, you can ignore this email.</p>'
            . '<p>Scorika</p></div>';
        $text = "Verify your email — Scorika\n\nOpen this link to activate your account:\n{$link}\n\nIf you did not create this account, ignore this email.\n";
        return HA_SendMail($to, $subject, $html, $text);
    }

    function HA_SendResetEmail($to, $token, $baseUrl = 'https://scorika.ir') {
        $baseUrl = rtrim((string)$baseUrl, '/');
        $link = $baseUrl . '/reset/' . rawurlencode($token);
        $subject = 'Reset your password — Scorika';
        $html = '<div style="font-family:Arial,Helvetica,sans-serif;line-height:1.6;color:#222">'
            . '<p>Hello,</p>'
            . '<p>We received a request to reset your Scorika password. Open this link:</p>'
            . '<p><a href="' . htmlspecialchars($link, ENT_QUOTES, 'UTF-8') . '">'
            . htmlspecialchars($link, ENT_QUOTES, 'UTF-8') . '</a></p>'
            . '<p style="color:#666;font-size:13px">This link expires in 1 hour. If you did not request a reset, ignore this email.</p>'
            . '<p>Scorika</p></div>';
        $text = "Reset your password — Scorika\n\nOpen this link (expires in 1 hour):\n{$link}\n\nIf you did not request this, ignore this email.\n";
        return HA_SendMail($to, $subject, $html, $text);
    }

    /*
     * user.act meanings (keep in sync with client):
     *   0 = email not verified yet (registration pending)
     *   1 = normal active user
     *   2 = commercial tier 1
     *   3 = commercial tier 2
     *   4 = commercial tier 3
     *   5 = recycled / empty pool row (u_name like DlT{id_user}; reusable for new signups)
     *   6 = blocked / disabled
     *   7 = admin (limited)
     *   8 = admin (elevated)
     *   9 = admin (full)
     */

    function HA_SendEmailAction($to, $token, $kind = 'verify', $baseUrl = 'https://scorika.ir') {
        $baseUrl = rtrim((string)$baseUrl, '/');
        if ($kind === 'link') {
            // مسیر SPA: /link-email/{token}
            $link = $baseUrl . '/link-email/' . rawurlencode($token);
            $subject = 'Link your Scorika accounts';
            $html = '<div style="font-family:Arial,Helvetica,sans-serif;line-height:1.6;color:#222">'
                . '<p>Hello,</p>'
                . '<p>Someone asked to connect another Scorika login to this email. If this is you, open the link:</p>'
                . '<p><a href="' . htmlspecialchars($link, ENT_QUOTES, 'UTF-8') . '">'
                . htmlspecialchars($link, ENT_QUOTES, 'UTF-8') . '</a></p>'
                . '<p style="color:#666;font-size:13px">If you did not request this, ignore this email.</p>'
                . '<p>Scorika</p></div>';
            $text = "Link your Scorika accounts\n\nOpen:\n{$link}\n\nIf you did not request this, ignore this email.\n";
            return HA_SendMail($to, $subject, $html, $text);
        }
        // add / change email — همان مسیر /verify که قبلاً در SPA بود (نه verify-email که 404 می‌داد)
        $link = $baseUrl . '/verify/' . rawurlencode($token);
        $subject = ($kind === 'change') ? 'Confirm your new email — Scorika' : 'Confirm your email — Scorika';
        $html = '<div style="font-family:Arial,Helvetica,sans-serif;line-height:1.6;color:#222">'
            . '<p>Hello,</p>'
            . '<p>Confirm this email for your Scorika account:</p>'
            . '<p><a href="' . htmlspecialchars($link, ENT_QUOTES, 'UTF-8') . '">'
            . htmlspecialchars($link, ENT_QUOTES, 'UTF-8') . '</a></p>'
            . '<p style="color:#666;font-size:13px">Link expires in 24 hours.</p>'
            . '<p>Scorika</p></div>';
        $text = "Confirm your email — Scorika\n\nOpen:\n{$link}\n";
        return HA_SendMail($to, $subject, $html, $text);
    }

    /** Decode user.u_data JSON object */
    function HA_UserDataArray($row) {
        if (!is_array($row) || empty($row['u_data'])) return [];
        $d = json_decode((string)$row['u_data'], true);
        return is_array($d) ? $d : [];
    }

    /**
     * Merge belongings from $fromId into $toId (email owner keeps identity).
     * Call BEFORE recycling $fromId.
     */
    function HA_MergeUserBelongings($conn, $fromId, $toId) {
        $fromId=(int)$fromId; $toId=(int)$toId;
        if($fromId<=0||$toId<=0||$fromId===$toId)return false;
        $conn->query("INSERT IGNORE INTO user_favorites (id_user,item_type,item_id,created_at) SELECT {$toId},item_type,item_id,created_at FROM user_favorites WHERE id_user={$fromId}");
        $st=$conn->prepare('DELETE FROM user_favorites WHERE id_user=?'); if($st){$st->bind_param('i',$fromId);$st->execute();}
        $conn->query("INSERT INTO user_history (id_user,item_type,item_id,played_at) SELECT {$toId},item_type,item_id,played_at FROM user_history WHERE id_user={$fromId} ON DUPLICATE KEY UPDATE played_at=GREATEST(user_history.played_at,VALUES(played_at))");
        $st=$conn->prepare('DELETE FROM user_history WHERE id_user=?'); if($st){$st->bind_param('i',$fromId);$st->execute();}
        $conn->query("UPDATE IGNORE user_devices SET id_user={$toId} WHERE id_user={$fromId}");
        $st=$conn->prepare('DELETE FROM user_devices WHERE id_user=?'); if($st){$st->bind_param('i',$fromId);$st->execute();}
        $st=$conn->prepare('SELECT id_tlg,tlg_photo,u_data FROM user WHERE id_user=? LIMIT 1');
        if($st){$st->bind_param('i',$fromId);$st->execute();$from=$st->get_result()->fetch_assoc();$st->bind_param('i',$toId);$st->execute();$to=$st->get_result()->fetch_assoc();
            if($from&&$to){
                $ft=trim((string)($from['id_tlg']??'0'));$tt=trim((string)($to['id_tlg']??'0'));
                if($ft!==''&&$ft!=='0'&&($tt===''||$tt==='0')){$u=$conn->prepare('UPDATE user SET id_tlg=? WHERE id_user=?');if($u){$u->bind_param('si',$ft,$toId);$u->execute();}}
                $fp=trim((string)($from['tlg_photo']??''));$tp=trim((string)($to['tlg_photo']??''));
                if($fp!==''&&$tp===''){$u=$conn->prepare('UPDATE user SET tlg_photo=? WHERE id_user=?');if($u){$u->bind_param('si',$fp,$toId);$u->execute();}}
                $fd=json_decode((string)($from['u_data']??''),true);$td=json_decode((string)($to['u_data']??''),true);if(!is_array($fd))$fd=[];if(!is_array($td))$td=[];
                foreach(['join','tmb','photo'] as $k)if(empty($td[$k])&&!empty($fd[$k]))$td[$k]=$fd[$k];
                $json=json_encode($td,JSON_UNESCAPED_UNICODE|JSON_UNESCAPED_SLASHES);$u=$conn->prepare('UPDATE user SET u_data=? WHERE id_user=?');if($u){$u->bind_param('si',$json,$toId);$u->execute();}
            }
        }
        return true;
    }

    /** Recycle a merged account while preserving its historical Telegram audit fields. */
    

    /**

    /** Mark user row as recycled pool (act=5, u_name=DlT{id}) */
    /** Recycle a merged account while preserving its historical Telegram audit fields. */
    function HA_RecycleUser($conn, $id_user) {
        $id_user = (int)$id_user;
        if ($id_user <= 0) return false;
        $uname = 'DlT' . $id_user;
        $act = 5;
        $empty = '';
        $zero = '0';
        $json = '{}';
        $st = $conn->prepare(
            'UPDATE user SET act = ?, u_name = ?, u_email = NULL, u_pass = ?, f_name = ?, l_name = ?,
             id_tlg = ?, u_data = ?, tlg_photo = ? WHERE id_user = ?'
        );
        if (!$st) return false;
        $st->bind_param('isssssssi', $act, $uname, $empty, $empty, $empty, $zero, $json, $empty, $id_user);
        return $st->execute();
    }

    function HA_StartEmailFlow($conn, $me, $emailIn) {
        $emailIn = strtolower(trim((string)$emailIn));
        $id_user = (int)$me['id_user'];
        $current = strtolower(trim((string)($me['u_email'] ?? '')));

        if ($current !== '' && $current === $emailIn) {
            return ['email_status' => 'unchanged'];
        }

        $chk = $conn->prepare('SELECT id_user, act, u_email, u_data FROM user WHERE u_email = ? LIMIT 1');
        $chk->bind_param('s', $emailIn);
        $chk->execute();
        $owner = $chk->get_result()->fetch_assoc();

        // --- email already on another account → link/merge claim ---
        if ($owner && (int)$owner['id_user'] !== $id_user) {
            if ((int)$owner['act'] === 6 || (int)$owner['act'] === 5) {
                return ['email_status' => 'unavailable', 'error' => 'email_unavailable'];
            }
            $raw = bin2hex(random_bytes(24));
            $tokenHash = hash('sha256', $raw);
            $data = HA_UserDataArray($owner);
            $data['link_token'] = $tokenHash;
            $data['link_exp'] = time() + 86400;
            $data['link_from'] = $id_user;
            $json = json_encode($data, JSON_UNESCAPED_UNICODE | JSON_UNESCAPED_SLASHES);
            $oid = (int)$owner['id_user'];
            $u = $conn->prepare('UPDATE user SET u_data = ? WHERE id_user = ?');
            $u->bind_param('si', $json, $oid);
            $u->execute();
            $mailOk = HA_SendEmailAction($emailIn, $raw, 'link');
            return [
                'email_status' => 'claim_sent',
                'mail_sent' => (bool)$mailOk,
                'message' => 'This email is already registered. If it is yours, check the inbox to link accounts.'
            ];
        }

        // --- free email (or same user changing toward free address) ---
        $raw = bin2hex(random_bytes(24));
        $tokenHash = hash('sha256', $raw);
        $data = HA_UserDataArray($me);
        $data['pending_email'] = $emailIn;
        $data['em_token'] = $tokenHash;
        $data['em_exp'] = time() + 86400;
        $data['em_mode'] = ($current === '') ? 'add' : 'change';
        $json = json_encode($data, JSON_UNESCAPED_UNICODE | JSON_UNESCAPED_SLASHES);
        $u = $conn->prepare('UPDATE user SET u_data = ? WHERE id_user = ?');
        $u->bind_param('si', $json, $id_user);
        $u->execute();
        $kind = ($current === '') ? 'add' : 'change';
        $mailOk = HA_SendEmailAction($emailIn, $raw, $kind);
        return [
            'email_status' => 'verification_sent',
            'mail_sent' => (bool)$mailOk,
            'pending_email' => $emailIn,
            'message' => 'Check your inbox to confirm this email.'
        ];
    }
    
    /** Scorika's canonical user-content IDs: Song=0, Book=1, Author=2. */
    function ContentTypeToInt($type) {
        static $map = ['song' => 0, 'book' => 1, 'author' => 2];
        $type = strtolower(trim((string)$type));
        return isset($map[$type]) ? $map[$type] : null;
    }
    
    function ContentTypeToString($int) {
        static $map = [0 => 'song', 1 => 'book', 2 => 'author'];
        $int = (int)$int;
        return isset($map[$int]) ? $map[$int] : null;
    }

    function PublicIdToReal($publicId, $IDHM) {
        return (int)$publicId - (int)$IDHM;
    }
    
    function RealIdToPublic($realId, $IDHM) {
        return (int)$realId + (int)$IDHM;
    }

        function UserPublicId($realId) {
        global $IDHM;
        return (int)$realId + (int)$IDHM;
    }
    
    
    function IssueSessionForDevice($conn, $id_user, $device_token, $device_type) {
        if (!IsJWTSecretConfigured()) return ['error' => 'auth_not_configured'];

        $refreshToken = bin2hex(random_bytes(48));
        $refreshHash  = hash('sha256', $refreshToken);
        $now = time();
        $ip  = isset($_SERVER['REMOTE_ADDR']) ? $_SERVER['REMOTE_ADDR'] : '';
    
        // اگر device_token از قبل باشد → آپدیت، وگرنه insert
        $stmt = $conn->prepare("
            INSERT INTO user_devices
                (device_token, id_user, device_type, refresh_token_hash, ip, created_at, last_active_at)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            ON DUPLICATE KEY UPDATE
                id_user = VALUES(id_user),
                device_type = VALUES(device_type),
                refresh_token_hash = VALUES(refresh_token_hash),
                ip = VALUES(ip),
                last_active_at = VALUES(last_active_at)
        ");
        $stmt->bind_param(
            "sisssii",
            $device_token,
            $id_user,
            $device_type,
            $refreshHash,
            $ip,
            $now,
            $now
        );
        $stmt->execute();
    
        $accessToken = GenerateJWT([
            'sub' => $id_user,
            'did' => $device_token,
            'exp' => $now + 86400
        ]);
    
        return [
            'access_token'  => $accessToken,
            'refresh_token' => $refreshToken
        ];
    }

/** Validate an active Scorika content row using its internal database ID. */
function S_user_content_exists($conn,$itemType,$itemId){
 $map=[0=>['song','id_song','song_act'],1=>['book','id_book','book_act'],2=>['author','id_author','author_act']];
 if(!isset($map[(int)$itemType])||(int)$itemId<=0)return false;
 [$table,$idCol,$actCol]=$map[(int)$itemType];
 $st=$conn->prepare("SELECT 1 FROM {$table} WHERE {$idCol}=? AND {$actCol}<>0 LIMIT 1");
 if(!$st)return false;$id=(int)$itemId;$st->bind_param('i',$id);$st->execute();$ok=$st->get_result()->num_rows>0;$st->close();return $ok;
}


/* Shared auth actions; QR pairing and TV-only actions are intentionally omitted. */
if($QJS==='ual'){
 header('Content-Type: application/json; charset=utf-8');header('Cache-Control: no-store, private, max-age=0');
 if(!isset($conn)||!($conn instanceof mysqli)){echo json_encode(['error'=>'database_unavailable']);exit();}
 $INPUT=file_get_contents('php://input');$JSD=json_decode($INPUT);$ACT=is_object($JSD)&&isset($JSD->a)?(string)$JSD->a:'';
 if($ACT===''){echo json_encode(['error'=>'invalid_payload']);exit();}
         if ($ACT == 'login_password') {
            if (!HA_RateLimit('login_password', 20, 600)) {
                echo json_encode(['error' => 'rate_limited']);
                exit();
            }

            $username    = isset($JSD->username) ? trim($JSD->username) : '';
            $password    = isset($JSD->password) ? $JSD->password : '';
            $deviceToken = isset($JSD->did) ? $JSD->did : '';
            $deviceType  = isset($JSD->device_type) ? $JSD->device_type : 'unknown';
        
            if (empty($username) || empty($password) || empty($deviceToken)) {
                echo json_encode(['error' => 'missing_credentials']);
                exit();
            }
        
            $stmt = $conn->prepare("SELECT * FROM user WHERE u_email = ? OR u_name = ? LIMIT 1");
            $stmt->bind_param("ss", $username, $username);
            $stmt->execute();
            $result = $stmt->get_result();
        
            if ($result->num_rows === 0) {
                echo json_encode(['error' => 'invalid_credentials']);
                exit();
            }
        
            $row = $result->fetch_assoc();

            $passHash = isset($row['u_pass']) ? (string)$row['u_pass'] : '';
            $passOk = false;
            if ($passHash !== '') {
                // هش مدرن bcrypt/argon
                if (password_verify($password, $passHash)) {
                    $passOk = true;
                }
                // پسورد قدیمی plaintext (قبل از password_hash)
                elseif ($passHash[0] !== '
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
/*
 * Entity endpoints.
 * "resq" means all active records; "top" and "promoted" are exact act
 * filters. List requests may pass page/per_page; numeric q1 values resolve
 * a single full entity. Keep these
 * selectors consistent across books, songs, and authors.
 */
if ($QJS === 'ep') {
    if (!isset($conn) || !($conn instanceof mysqli)) {
        S_json_response(['error' => 'database_unavailable'], 503);
    }

    if ($Page === 'book') {
        if ($Q1 === '' || $Q1 === 'resq') {
            S_json_response(S_get_books($conn, $IDHM, null, null, $PageNumber, $PageSize));
        }
        if ($Q1 === 'top' || $Q1 === 'promoted') {
            S_json_response(S_get_books($conn, $IDHM, null, $Q1 === 'top' ? 2 : 3, $PageNumber, $PageSize));
        }
        if (ctype_digit($Q1)) {
            $items = S_get_books($conn, $IDHM, ((int)$Q1) - $IDHM);
            S_json_response(isset($items[0]) ? ['book' => $items[0]] : []);
        }
        S_json_response([]);
    }

    if ($Page === 'song') {
        if ($Q1 === '' || $Q1 === 'resq') S_json_response(S_get_songs($conn, $IDHM, null, $PageNumber, $PageSize));
        if ($Q1 === 'top' || $Q1 === 'promoted') {
            S_json_response(S_get_songs($conn, $IDHM, $Q1 === 'top' ? 2 : 3, $PageNumber, $PageSize));
        }
        if (ctype_digit($Q1)) {
            $items = S_get_song($conn, $IDHM, ((int)$Q1) - $IDHM);
            S_json_response(isset($items[0]) ? ['song' => $items[0]] : []);
        }
        S_json_response([]);
    }

    if ($Page === 'author') {
        if ($Q1 === '' || $Q1 === 'resq') {
            S_json_response(S_get_author($conn, $IDHM, null, null, $PageNumber, $PageSize));
        }
        if ($Q1 === 'top' || $Q1 === 'promoted') {
            S_json_response(S_get_author($conn, $IDHM, null, $Q1 === 'top' ? 2 : 3, $PageNumber, $PageSize));
        }
        if (ctype_digit($Q1)) {
            $items = S_get_author($conn, $IDHM, ((int)$Q1) - $IDHM);
            S_json_response(isset($items[0]) ? ['author' => $items[0]] : []);
        }
        S_json_response([]);
    }

    /*
     * Unified search returns independent song, book, and author arrays.
     * Each category matches its canonical database name and localized names
     * in the corresponding *_data.names object. Active promoted/top records
     * rank first, then database ID provides a stable tie-breaker.
     */
    if ($Page === 'search') {
        $term = $Q1 !== '' ? $Q1 : $Q;
        if ($term === '') S_json_response(['q' => '', 'songs' => [], 'books' => [], 'authors' => [], 'pagination' => []]);

        $searchCategory = isset($_REQUEST['category']) ? strtolower(trim((string)$_REQUEST['category'])) : '';
        $validCategories = ['songs', 'books', 'authors'];
        if ($searchCategory !== '' && !in_array($searchCategory, $validCategories, true)) {
            S_json_response(['error' => 'invalid_search_category'], 400);
        }
        $searchPage = $PageNumber !== null ? $PageNumber : 1;
        $searchLimit = $PageSize + 1;
        $searchOffset = ($searchPage - 1) * $PageSize;
        $like = '%' . $term . '%';
        $search = ['q' => $term, 'songs' => [], 'books' => [], 'authors' => [], 'pagination' => []];
        $categoriesToFetch = $searchCategory !== '' ? [$searchCategory] : $validCategories;

        /*
         * Search pages are independent per category. Each query fetches one
         * extra row as a has-more sentinel; clients display 20 and request
         * the next page for only the active category.
         */
        foreach ($categoriesToFetch as $category) {
            if ($category === 'songs') {
                $stmt = $conn->prepare(
                    "SELECT id_song, song_name, song_data, song_act
                     FROM song
                     WHERE song_act <> 0
                       AND (song_name LIKE ?
                            OR JSON_UNQUOTE(JSON_EXTRACT(song_data, '$.names.en')) LIKE ?
                            OR JSON_UNQUOTE(JSON_EXTRACT(song_data, '$.names.fa')) LIKE ?)
                     ORDER BY song_act DESC, id_song ASC
                     LIMIT ? OFFSET ?"
                );
            } elseif ($category === 'books') {
                $stmt = $conn->prepare(
                    "SELECT id_book, book_name, book_data, book_act
                     FROM book
                     WHERE book_act <> 0
                       AND (book_name LIKE ?
                            OR JSON_UNQUOTE(JSON_EXTRACT(book_data, '$.names.en')) LIKE ?
                            OR JSON_UNQUOTE(JSON_EXTRACT(book_data, '$.names.fa')) LIKE ?)
                     ORDER BY book_act DESC, id_book ASC
                     LIMIT ? OFFSET ?"
                );
            } else {
                $stmt = $conn->prepare(
                    "SELECT id_author, author_name, author_data, author_act
                     FROM author
                     WHERE author_act <> 0
                       AND (author_name LIKE ?
                            OR JSON_UNQUOTE(JSON_EXTRACT(author_data, '$.names.en')) LIKE ?
                            OR JSON_UNQUOTE(JSON_EXTRACT(author_data, '$.names.fa')) LIKE ?)
                     ORDER BY author_act DESC, id_author ASC
                     LIMIT ? OFFSET ?"
                );
            }

            if (!$stmt) S_json_response(['error' => 'search_query_failed'], 500);
            $stmt->bind_param('sssii', $like, $like, $like, $searchLimit, $searchOffset);
            if (!$stmt->execute()) { $stmt->close(); S_json_response(['error' => 'search_query_failed'], 500); }

            $result = $stmt->get_result();
            $rows = [];
            while ($row = $result->fetch_assoc()) $rows[] = $row;
            $stmt->close();

            $hasMore = count($rows) > $PageSize;
            if ($hasMore) array_pop($rows);

            foreach ($rows as $row) {
                if ($category === 'songs') {
                    $item = S_song_summary($row, $IDHM);
                    unset($item['xml'], $item['xmls'], $item['lrc'], $item['ins']);
                    $search['songs'][] = $item;
                } elseif ($category === 'books') {
                    $search['books'][] = S_book_summary($row, $IDHM, $conn);
                } else {
                    $search['authors'][] = S_author_summary($row, $IDHM);
                }
            }

            $search['pagination'][$category] = [
                'page' => $searchPage,
                'per_page' => $PageSize,
                'has_more' => $hasMore
            ];
        }

        S_json_response($search);
    }
}

/*
 * Unknown/non-JSON requests are intentionally not handled here.
 * Control returns to index.php so its normal web-app shell can be rendered.
 */
/* Non-JSON page requests continue into the HTML shell in index.php. */
 && hash_equals($passHash, $password)) {
                    $passOk = true;
                    // ارتقا به هش
                    $newHash = password_hash($password, PASSWORD_DEFAULT);
                    if ($newHash) {
                        $up = $conn->prepare('UPDATE user SET u_pass = ? WHERE id_user = ?');
                        if ($up) {
                            $uid = (int)$row['id_user'];
                            $up->bind_param('si', $newHash, $uid);
                            $up->execute();
                        }
                    }
                }
            }
            if (!$passOk) {
                echo json_encode(['error' => 'invalid_credentials']);
                exit();
            }

            // act: see HA_User act comments (0 verify, 1 normal, 2-4 commercial, 5 recycled, 6 blocked, 7-9 admin)
            $actRaw = $row['act'] ?? null;
            if ($actRaw !== null && $actRaw !== '' && (int)$actRaw === 0) {
                echo json_encode([
                    'error' => 'email_not_verified',
                    'email' => $row['u_email'] ?? ''
                ]);
                exit();
            }
            if ($actRaw !== null && $actRaw !== '' && ((int)$actRaw === 5 || (int)$actRaw === 6)) {
                echo json_encode(['error' => 'account_disabled']);
                exit();
            }
        
            $session = IssueSessionForDevice($conn, $row['id_user'], $deviceToken, $deviceType);
            if (!$session || !empty($session['error'])) { echo json_encode(['error' => 'auth_not_configured']); exit(); }
        
            // لیست دستگاه‌های فعال این کاربر
            $devStmt = $conn->prepare("
                SELECT device_token, device_type, device_label, ip, created_at, last_active_at
                FROM user_devices
                WHERE id_user = ?
                ORDER BY last_active_at DESC
            ");
            $devStmt->bind_param("i", $row['id_user']);
            $devStmt->execute();
            $devResult = $devStmt->get_result();
        
            $devicesList = [];
            while ($d = $devResult->fetch_assoc()) {
                $devicesList[] = [
                    'did'          => $d['device_token'],
                    'device_type'  => $d['device_type'],
                    'device_label' => $d['device_label'],
                    'ip'           => $d['ip'],
                    'created_at'   => (int)$d['created_at'],
                    'last_active'  => (int)$d['last_active_at'],
                    'is_current'   => ($d['device_token'] === $deviceToken)
                ];
            }

            // ستون متا در جدول: u_data (نه user_data)
            $metaRaw = $row['u_data'] ?? ($row['user_data'] ?? null);
            $meta = null;
            if (is_string($metaRaw) && $metaRaw !== '') {
                $meta = json_decode($metaRaw);
            }
        
            echo json_encode([
                'access_token'  => $session['access_token'],
                'refresh_token' => $session['refresh_token'],
                'id_user'       => (int)$row['id_user'] + $IDHM,
                'user_name'     => $row['u_name'],
                'first_name'    => $row['f_name'],
                'last_name'     => $row['l_name'],
                'email'         => $row['u_email'],
                'act'           => (int)($actRaw !== null && $actRaw !== '' ? $actRaw : 1),
                'meta'          => $meta,
                'devices'       => $devicesList
            ]);
            exit();
        }

        // ---- ثبت‌نام با ایمیل ----

        if ($ACT == 'register_email') {
            if (!HA_RateLimit('register_email', 5, 3600)) {
                echo json_encode(['error' => 'rate_limited']);
                exit();
            }
            $email    = isset($JSD->email) ? strtolower(trim((string)$JSD->email)) : '';
            $password = isset($JSD->password) ? (string)$JSD->password : '';
            $u_name   = isset($JSD->username) ? trim((string)$JSD->username) : '';

            if ($email === '' || !filter_var($email, FILTER_VALIDATE_EMAIL)) {
                echo json_encode(['error' => 'invalid_email']);
                exit();
            }
            if (strlen($password) < 6) {
                echo json_encode(['error' => 'password_too_short']);
                exit();
            }
            if ($u_name === '') {
                $u_name = preg_replace('/[^a-zA-Z0-9_\.\-]/', '', strstr($email, '@', true) ?: 'user');
                if ($u_name === '') $u_name = 'user' . substr(md5($email), 0, 6);
            }
            if (strlen($u_name) < 3) {
                echo json_encode(['error' => 'invalid_username']);
                exit();
            }

            // ایمیل تکراری
            $chk = $conn->prepare('SELECT id_user, act, u_data FROM user WHERE u_email = ? LIMIT 1');
            $chk->bind_param('s', $email);
            $chk->execute();
            $exist = $chk->get_result()->fetch_assoc();
            if ($exist) {
                if ((int)$exist['act'] === 0) {
                    // حساب تأییدنشده → توکن جدید + ارسال دوباره
                    $token = bin2hex(random_bytes(24));
                    $data = [];
                    if (!empty($exist['u_data'])) {
                        $decoded = json_decode($exist['u_data'], true);
                        if (is_array($decoded)) $data = $decoded;
                    }
                    $data['ev_token'] = hash('sha256', $token);
                    $data['ev_exp']   = time() + 86400;
                    $json = json_encode($data, JSON_UNESCAPED_UNICODE | JSON_UNESCAPED_SLASHES);
                    $upd = $conn->prepare('UPDATE user SET u_data = ?, u_pass = ? WHERE id_user = ?');
                    $hash = password_hash($password, PASSWORD_DEFAULT);
                    $uid = (int)$exist['id_user'];
                    $upd->bind_param('ssi', $json, $hash, $uid);
                    $upd->execute();
                    $mailOk = HA_SendVerifyEmail($email, $token);
                    echo json_encode([
                        'ok' => true,
                        'pending_verify' => true,
                        'resent' => true,
                        'mail_sent' => $mailOk
                    ]);
                    exit();
                }
                echo json_encode(['error' => 'email_taken']);
                exit();
            }

            // یوزرنیم تکراری → پسوند عددی
            $baseName = $u_name;
            $try = 0;
            while ($try < 20) {
                $cand = $try === 0 ? $baseName : ($baseName . $try);
                $chk2 = $conn->prepare('SELECT id_user FROM user WHERE u_name = ? LIMIT 1');
                $chk2->bind_param('s', $cand);
                $chk2->execute();
                if (!$chk2->get_result()->fetch_assoc()) {
                    $u_name = $cand;
                    break;
                }
                $try++;
            }

            $token = bin2hex(random_bytes(24));
            $hash  = password_hash($password, PASSWORD_DEFAULT);
            $join  = time();
            $u_data = json_encode([
                'join'     => $join,
                'ev_token' => hash('sha256', $token),
                'ev_exp'   => $join + 86400
            ], JSON_UNESCAPED_UNICODE | JSON_UNESCAPED_SLASHES);
            $act = 0; // تأییدنشده
            $id_tlg = 0;
            $f_name = '';
            $l_name = '';
            $u_ref  = '';

            $ins = $conn->prepare(
                'INSERT INTO user (id_tlg, u_name, u_pass, f_name, l_name, u_email, u_data, u_ref, act)
                 VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)'
            );
            if (!$ins) {
                echo json_encode(['error' => 'db_error', 'detail' => $conn->error]);
                exit();
            }
            $ins->bind_param(
                'isssssssi',
                $id_tlg, $u_name, $hash, $f_name, $l_name, $email, $u_data, $u_ref, $act
            );
            if (!$ins->execute()) {
                echo json_encode(['error' => 'create_failed', 'detail' => $ins->error]);
                exit();
            }

            $mailOk = HA_SendVerifyEmail($email, $token);
            echo json_encode([
                'ok' => true,
                'pending_verify' => true,
                'mail_sent' => $mailOk,
                'user_name' => $u_name
            ]);
            exit();
        }

        // ---- تأیید ایمیل ----

        if ($ACT == 'verify_email') {
            $token = isset($JSD->token) ? trim((string)$JSD->token) : '';
            if ($token === '' || strlen($token) < 16) {
                echo json_encode(['error' => 'invalid_token']);
                exit();
            }
            $tokenHash = hash('sha256', $token);

            // توکن هش‌شده داخل u_data ذخیره شده
            $like = '%' . $conn->real_escape_string($tokenHash) . '%';
            $sql = "SELECT id_user, act, u_data, u_email FROM user WHERE act = 0 AND u_data LIKE '{$like}' LIMIT 5";
            $res = $conn->query($sql);
            $found = null;
            $data = null;
            if ($res) {
                while ($row = $res->fetch_assoc()) {
                    $decoded = json_decode($row['u_data'] ?? '', true);
                    if (!is_array($decoded)) continue;
                    if (empty($decoded['ev_token']) || !hash_equals((string)$decoded['ev_token'], $tokenHash)) continue;
                    if (empty($decoded['ev_exp']) || (int)$decoded['ev_exp'] < time()) {
                        echo json_encode(['error' => 'token_expired']);
                        exit();
                    }
                    $found = $row;
                    $data = $decoded;
                    break;
                }
            }

            if (!$found || !$data) {
                echo json_encode(['error' => 'invalid_token']);
                exit();
            }

            unset($data['ev_token'], $data['ev_exp']);
            $data['email_verified_at'] = time();
            $json = json_encode($data, JSON_UNESCAPED_UNICODE | JSON_UNESCAPED_SLASHES);
            $uid = (int)$found['id_user'];
            $act = 1;
            $upd = $conn->prepare('UPDATE user SET act = ?, u_data = ? WHERE id_user = ?');
            $upd->bind_param('isi', $act, $json, $uid);
            $upd->execute();

            echo json_encode([
                'ok' => true,
                'email' => $found['u_email']
            ]);
            exit();
        }

        // ---- ارسال دوباره ایمیل تأیید ----

        if ($ACT == 'resend_verify_email') {
            if (!HA_RateLimit('resend_verify_email', 5, 3600)) {
                echo json_encode(['error' => 'rate_limited']);
                exit();
            }
            $email = isset($JSD->email) ? strtolower(trim((string)$JSD->email)) : '';
            if ($email === '' || !filter_var($email, FILTER_VALIDATE_EMAIL)) {
                echo json_encode(['error' => 'invalid_email']);
                exit();
            }

            $stmt = $conn->prepare('SELECT id_user, act, u_data FROM user WHERE u_email = ? LIMIT 1');
            $stmt->bind_param('s', $email);
            $stmt->execute();
            $row = $stmt->get_result()->fetch_assoc();
            if (!$row) {
                // برای جلوگیری از enumeration همیشه ok بده
                echo json_encode(['ok' => true, 'mail_sent' => true]);
                exit();
            }
            if ((int)$row['act'] !== 0) {
                echo json_encode(['ok' => true, 'already_verified' => true]);
                exit();
            }

            $token = bin2hex(random_bytes(24));
            $data = [];
            if (!empty($row['u_data'])) {
                $decoded = json_decode($row['u_data'], true);
                if (is_array($decoded)) $data = $decoded;
            }
            $data['ev_token'] = hash('sha256', $token);
            $data['ev_exp']   = time() + 86400;
            $json = json_encode($data, JSON_UNESCAPED_UNICODE | JSON_UNESCAPED_SLASHES);
            $uid = (int)$row['id_user'];
            $upd = $conn->prepare('UPDATE user SET u_data = ? WHERE id_user = ?');
            $upd->bind_param('si', $json, $uid);
            $upd->execute();

            $mailOk = HA_SendVerifyEmail($email, $token);
            echo json_encode(['ok' => true, 'mail_sent' => $mailOk]);
            exit();
        }

        // ---- درخواست بازیابی رمز ----

        if ($ACT == 'request_password_reset') {
            if (!HA_RateLimit('request_password_reset', 5, 3600)) {
                echo json_encode(['error' => 'rate_limited']);
                exit();
            }
            $email = isset($JSD->email) ? strtolower(trim((string)$JSD->email)) : '';
            if ($email === '' || !filter_var($email, FILTER_VALIDATE_EMAIL)) {
                echo json_encode(['error' => 'invalid_email']);
                exit();
            }
            $stmt = $conn->prepare('SELECT id_user, act, u_data FROM user WHERE u_email = ? LIMIT 1');
            $stmt->bind_param('s', $email);
            $stmt->execute();
            $row = $stmt->get_result()->fetch_assoc();
            // همیشه پاسخ یکسان (ضد enumeration)
            if ($row && (int)$row['act'] !== 6) {
                $token = bin2hex(random_bytes(24));
                $data = [];
                if (!empty($row['u_data'])) {
                    $decoded = json_decode($row['u_data'], true);
                    if (is_array($decoded)) $data = $decoded;
                }
                $data['rp_token'] = hash('sha256', $token);
                $data['rp_exp']   = time() + 3600;
                $json = json_encode($data, JSON_UNESCAPED_UNICODE | JSON_UNESCAPED_SLASHES);
                $uid = (int)$row['id_user'];
                $upd = $conn->prepare('UPDATE user SET u_data = ? WHERE id_user = ?');
                $upd->bind_param('si', $json, $uid);
                $upd->execute();
                $mailOk = HA_SendResetEmail($email, $token);
                echo json_encode(['ok' => true, 'mail_sent' => $mailOk]);
                exit();
            }
            echo json_encode(['ok' => true, 'mail_sent' => true]);
            exit();
        }

        // ---- اعمال رمز جدید با توکن ----

        if ($ACT == 'reset_password') {
            if (!HA_RateLimit('reset_password', 10, 3600)) {
                echo json_encode(['error' => 'rate_limited']);
                exit();
            }
            $token = isset($JSD->token) ? trim((string)$JSD->token) : '';
            $password = isset($JSD->password) ? (string)$JSD->password : '';
            if ($token === '' || strlen($token) < 16) {
                echo json_encode(['error' => 'invalid_token']);
                exit();
            }
            if (strlen($password) < 6) {
                echo json_encode(['error' => 'password_too_short']);
                exit();
            }
            $tokenHash = hash('sha256', $token);
            $like = '%' . $conn->real_escape_string($tokenHash) . '%';
            $sql = "SELECT id_user, act, u_data, u_email FROM user WHERE u_data LIKE '{$like}' LIMIT 5";
            $res = $conn->query($sql);
            $found = null;
            $data = null;
            if ($res) {
                while ($row = $res->fetch_assoc()) {
                    $decoded = json_decode($row['u_data'] ?? '', true);
                    if (!is_array($decoded)) continue;
                    if (empty($decoded['rp_token']) || !hash_equals((string)$decoded['rp_token'], $tokenHash)) continue;
                    if (empty($decoded['rp_exp']) || (int)$decoded['rp_exp'] < time()) {
                        echo json_encode(['error' => 'token_expired']);
                        exit();
                    }
                    if ((int)$row['act'] === 6) {
                        echo json_encode(['error' => 'account_disabled']);
                        exit();
                    }
                    $found = $row;
                    $data = $decoded;
                    break;
                }
            }
            if (!$found || !$data) {
                echo json_encode(['error' => 'invalid_token']);
                exit();
            }
            unset($data['rp_token'], $data['rp_exp']);
            $data['password_reset_at'] = time();
            $json = json_encode($data, JSON_UNESCAPED_UNICODE | JSON_UNESCAPED_SLASHES);
            $hash = password_hash($password, PASSWORD_DEFAULT);
            $uid = (int)$found['id_user'];
            $upd = $conn->prepare('UPDATE user SET u_pass = ?, u_data = ? WHERE id_user = ?');
            $upd->bind_param('ssi', $hash, $json, $uid);
            $upd->execute();
            echo json_encode(['ok' => true, 'email' => $found['u_email']]);
            exit();
        }

        // ---- تغییر پسورد وقتی لاگین است ----

        if ($ACT == 'change_password') {
            if (!HA_RateLimit('change_password', 10, 3600)) {
                echo json_encode(['error' => 'rate_limited']);
                exit();
            }
            $id_user = (int) GetUserIdFromAccessToken();
            if ($id_user <= 0) {
                echo json_encode(['error' => 'unauthorized']);
                exit();
            }
            $oldPass = isset($JSD->old_password) ? (string)$JSD->old_password : '';
            $newPass = isset($JSD->new_password) ? (string)$JSD->new_password : '';
            if ($oldPass === '' || $newPass === '') {
                echo json_encode(['error' => 'missing_fields']);
                exit();
            }
            if (strlen($newPass) < 6) {
                echo json_encode(['error' => 'password_too_short']);
                exit();
            }
            $stmt = $conn->prepare('SELECT id_user, u_pass, act FROM user WHERE id_user = ? LIMIT 1');
            $stmt->bind_param('i', $id_user);
            $stmt->execute();
            $row = $stmt->get_result()->fetch_assoc();
            if (!$row) {
                echo json_encode(['error' => 'unauthorized']);
                exit();
            }
            if ((int)$row['act'] === 6) {
                echo json_encode(['error' => 'account_disabled']);
                exit();
            }
            $hash = (string)($row['u_pass'] ?? '');
            $ok = false;
            if ($hash !== '') {
                if (password_verify($oldPass, $hash)) $ok = true;
                elseif (isset($hash[0]) && $hash[0] !== '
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
/*
 * Entity endpoints.
 * "resq" means all active records; "top" and "promoted" are exact act
 * filters. List requests may pass page/per_page; numeric q1 values resolve
 * a single full entity. Keep these
 * selectors consistent across books, songs, and authors.
 */
if ($QJS === 'ep') {
    if (!isset($conn) || !($conn instanceof mysqli)) {
        S_json_response(['error' => 'database_unavailable'], 503);
    }

    if ($Page === 'book') {
        if ($Q1 === '' || $Q1 === 'resq') {
            S_json_response(S_get_books($conn, $IDHM, null, null, $PageNumber, $PageSize));
        }
        if ($Q1 === 'top' || $Q1 === 'promoted') {
            S_json_response(S_get_books($conn, $IDHM, null, $Q1 === 'top' ? 2 : 3, $PageNumber, $PageSize));
        }
        if (ctype_digit($Q1)) {
            $items = S_get_books($conn, $IDHM, ((int)$Q1) - $IDHM);
            S_json_response(isset($items[0]) ? ['book' => $items[0]] : []);
        }
        S_json_response([]);
    }

    if ($Page === 'song') {
        if ($Q1 === '' || $Q1 === 'resq') S_json_response(S_get_songs($conn, $IDHM, null, $PageNumber, $PageSize));
        if ($Q1 === 'top' || $Q1 === 'promoted') {
            S_json_response(S_get_songs($conn, $IDHM, $Q1 === 'top' ? 2 : 3, $PageNumber, $PageSize));
        }
        if (ctype_digit($Q1)) {
            $items = S_get_song($conn, $IDHM, ((int)$Q1) - $IDHM);
            S_json_response(isset($items[0]) ? ['song' => $items[0]] : []);
        }
        S_json_response([]);
    }

    if ($Page === 'author') {
        if ($Q1 === '' || $Q1 === 'resq') {
            S_json_response(S_get_author($conn, $IDHM, null, null, $PageNumber, $PageSize));
        }
        if ($Q1 === 'top' || $Q1 === 'promoted') {
            S_json_response(S_get_author($conn, $IDHM, null, $Q1 === 'top' ? 2 : 3, $PageNumber, $PageSize));
        }
        if (ctype_digit($Q1)) {
            $items = S_get_author($conn, $IDHM, ((int)$Q1) - $IDHM);
            S_json_response(isset($items[0]) ? ['author' => $items[0]] : []);
        }
        S_json_response([]);
    }

    /*
     * Unified search returns independent song, book, and author arrays.
     * Each category matches its canonical database name and localized names
     * in the corresponding *_data.names object. Active promoted/top records
     * rank first, then database ID provides a stable tie-breaker.
     */
    if ($Page === 'search') {
        $term = $Q1 !== '' ? $Q1 : $Q;
        if ($term === '') S_json_response(['q' => '', 'songs' => [], 'books' => [], 'authors' => [], 'pagination' => []]);

        $searchCategory = isset($_REQUEST['category']) ? strtolower(trim((string)$_REQUEST['category'])) : '';
        $validCategories = ['songs', 'books', 'authors'];
        if ($searchCategory !== '' && !in_array($searchCategory, $validCategories, true)) {
            S_json_response(['error' => 'invalid_search_category'], 400);
        }
        $searchPage = $PageNumber !== null ? $PageNumber : 1;
        $searchLimit = $PageSize + 1;
        $searchOffset = ($searchPage - 1) * $PageSize;
        $like = '%' . $term . '%';
        $search = ['q' => $term, 'songs' => [], 'books' => [], 'authors' => [], 'pagination' => []];
        $categoriesToFetch = $searchCategory !== '' ? [$searchCategory] : $validCategories;

        /*
         * Search pages are independent per category. Each query fetches one
         * extra row as a has-more sentinel; clients display 20 and request
         * the next page for only the active category.
         */
        foreach ($categoriesToFetch as $category) {
            if ($category === 'songs') {
                $stmt = $conn->prepare(
                    "SELECT id_song, song_name, song_data, song_act
                     FROM song
                     WHERE song_act <> 0
                       AND (song_name LIKE ?
                            OR JSON_UNQUOTE(JSON_EXTRACT(song_data, '$.names.en')) LIKE ?
                            OR JSON_UNQUOTE(JSON_EXTRACT(song_data, '$.names.fa')) LIKE ?)
                     ORDER BY song_act DESC, id_song ASC
                     LIMIT ? OFFSET ?"
                );
            } elseif ($category === 'books') {
                $stmt = $conn->prepare(
                    "SELECT id_book, book_name, book_data, book_act
                     FROM book
                     WHERE book_act <> 0
                       AND (book_name LIKE ?
                            OR JSON_UNQUOTE(JSON_EXTRACT(book_data, '$.names.en')) LIKE ?
                            OR JSON_UNQUOTE(JSON_EXTRACT(book_data, '$.names.fa')) LIKE ?)
                     ORDER BY book_act DESC, id_book ASC
                     LIMIT ? OFFSET ?"
                );
            } else {
                $stmt = $conn->prepare(
                    "SELECT id_author, author_name, author_data, author_act
                     FROM author
                     WHERE author_act <> 0
                       AND (author_name LIKE ?
                            OR JSON_UNQUOTE(JSON_EXTRACT(author_data, '$.names.en')) LIKE ?
                            OR JSON_UNQUOTE(JSON_EXTRACT(author_data, '$.names.fa')) LIKE ?)
                     ORDER BY author_act DESC, id_author ASC
                     LIMIT ? OFFSET ?"
                );
            }

            if (!$stmt) S_json_response(['error' => 'search_query_failed'], 500);
            $stmt->bind_param('sssii', $like, $like, $like, $searchLimit, $searchOffset);
            if (!$stmt->execute()) { $stmt->close(); S_json_response(['error' => 'search_query_failed'], 500); }

            $result = $stmt->get_result();
            $rows = [];
            while ($row = $result->fetch_assoc()) $rows[] = $row;
            $stmt->close();

            $hasMore = count($rows) > $PageSize;
            if ($hasMore) array_pop($rows);

            foreach ($rows as $row) {
                if ($category === 'songs') {
                    $item = S_song_summary($row, $IDHM);
                    unset($item['xml'], $item['xmls'], $item['lrc'], $item['ins']);
                    $search['songs'][] = $item;
                } elseif ($category === 'books') {
                    $search['books'][] = S_book_summary($row, $IDHM, $conn);
                } else {
                    $search['authors'][] = S_author_summary($row, $IDHM);
                }
            }

            $search['pagination'][$category] = [
                'page' => $searchPage,
                'per_page' => $PageSize,
                'has_more' => $hasMore
            ];
        }

        S_json_response($search);
    }
}

/*
 * Unknown/non-JSON requests are intentionally not handled here.
 * Control returns to index.php so its normal web-app shell can be rendered.
 */
/* Non-JSON page requests continue into the HTML shell in index.php. */
 && hash_equals($hash, $oldPass)) $ok = true;
            }
            if (!$ok) {
                echo json_encode(['error' => 'wrong_password']);
                exit();
            }
            $newHash = password_hash($newPass, PASSWORD_DEFAULT);
            $upd = $conn->prepare('UPDATE user SET u_pass = ? WHERE id_user = ?');
            $upd->bind_param('si', $newHash, $id_user);
            $upd->execute();
            echo json_encode(['ok' => true]);
            exit();
        }

        // ---- به‌روزرسانی پروفایل (بدون اعمال مستقیم ایمیل) ----

        if ($ACT == 'update_profile') {
            if (!HA_RateLimit('update_profile', 30, 600)) {
                echo json_encode(['error' => 'rate_limited']);
                exit();
            }
            $id_user = (int) GetUserIdFromAccessToken();
            if ($id_user <= 0) {
                echo json_encode(['error' => 'unauthorized']);
                exit();
            }
            $st = $conn->prepare('SELECT * FROM user WHERE id_user = ? LIMIT 1');
            $st->bind_param('i', $id_user);
            $st->execute();
            $me = $st->get_result()->fetch_assoc();
            if (!$me || (int)$me['act'] === 5 || (int)$me['act'] === 6) {
                echo json_encode(['error' => 'unauthorized']);
                exit();
            }

            $username = isset($JSD->username) ? trim((string)$JSD->username) : null;
            $f_name   = isset($JSD->first_name) ? trim((string)$JSD->first_name) : null;
            $l_name   = isset($JSD->last_name) ? trim((string)$JSD->last_name) : null;
            $emailIn  = isset($JSD->email) ? strtolower(trim((string)$JSD->email)) : '';

            if ($username !== null) {
                if (strlen($username) < 3) {
                    echo json_encode(['error' => 'invalid_username']);
                    exit();
                }
                $chk = $conn->prepare('SELECT id_user FROM user WHERE u_name = ? AND id_user != ? LIMIT 1');
                $chk->bind_param('si', $username, $id_user);
                $chk->execute();
                if ($chk->get_result()->num_rows > 0) {
                    echo json_encode(['error' => 'username_taken']);
                    exit();
                }
                $u = $conn->prepare('UPDATE user SET u_name = ? WHERE id_user = ?');
                $u->bind_param('si', $username, $id_user);
                $u->execute();
            }
            if ($f_name !== null || $l_name !== null) {
                $fn = $f_name !== null ? $f_name : (string)($me['f_name'] ?? '');
                $ln = $l_name !== null ? $l_name : (string)($me['l_name'] ?? '');
                $u = $conn->prepare('UPDATE user SET f_name = ?, l_name = ? WHERE id_user = ?');
                $u->bind_param('ssi', $fn, $ln, $id_user);
                $u->execute();
            }

            $emailResult = null;
            if ($emailIn !== '') {
                if (!filter_var($emailIn, FILTER_VALIDATE_EMAIL)) {
                    echo json_encode(['error' => 'invalid_email']);
                    exit();
                }
                $emailResult = HA_StartEmailFlow($conn, $me, $emailIn);
            }

            // refresh me
            $st->execute();
            $me2 = $st->get_result()->fetch_assoc();
            $out = [
                'ok' => true,
                'user_name'  => $me2['u_name'] ?? null,
                'first_name' => $me2['f_name'] ?? null,
                'last_name'  => $me2['l_name'] ?? null,
                'email'      => $me2['u_email'] ?? null,
            ];
            if (is_array($emailResult)) {
                $out = array_merge($out, $emailResult);
            }
            echo json_encode($out);
            exit();
        }

        // ---- درخواست ایمیل (افزودن / تغییر) — همیشه لینک توکن ----

        if ($ACT == 'request_email_change' || $ACT == 'request_email_add') {
            if (!HA_RateLimit('request_email_change', 5, 3600)) {
                echo json_encode(['error' => 'rate_limited']);
                exit();
            }
            $id_user = (int) GetUserIdFromAccessToken();
            if ($id_user <= 0) {
                echo json_encode(['error' => 'unauthorized']);
                exit();
            }
            $emailIn = isset($JSD->email) ? strtolower(trim((string)$JSD->email)) : '';
            if ($emailIn === '' || !filter_var($emailIn, FILTER_VALIDATE_EMAIL)) {
                echo json_encode(['error' => 'invalid_email']);
                exit();
            }
            $st = $conn->prepare('SELECT * FROM user WHERE id_user = ? LIMIT 1');
            $st->bind_param('i', $id_user);
            $st->execute();
            $me = $st->get_result()->fetch_assoc();
            if (!$me || (int)$me['act'] === 5 || (int)$me['act'] === 6) {
                echo json_encode(['error' => 'unauthorized']);
                exit();
            }
            $emailResult = HA_StartEmailFlow($conn, $me, $emailIn);
            echo json_encode(array_merge(['ok' => true], is_array($emailResult) ? $emailResult : []));
            exit();
        }

        // ---- تأیید توکن ایمیل / لینک مرج ----

        if ($ACT == 'confirm_email_token') {
            if (!HA_RateLimit('confirm_email_token', 20, 600)) {
                echo json_encode(['error' => 'rate_limited']);
                exit();
            }
            $token = isset($JSD->token) ? trim((string)$JSD->token) : '';
            if ($token === '' || strlen($token) < 16) {
                echo json_encode(['error' => 'invalid_token']);
                exit();
            }
            $tokenHash = hash('sha256', $token);
            $like = '%' . $conn->real_escape_string(substr($tokenHash, 0, 16)) . '%';
            // جست‌وجو در u_data برای em_token یا link_token
            $sql = "SELECT * FROM user WHERE u_data LIKE '{$like}' LIMIT 20";
            $res = $conn->query($sql);
            $found = null;
            $data = null;
            $mode = null;
            if ($res) {
                while ($row = $res->fetch_assoc()) {
                    $d = HA_UserDataArray($row);
                    if (!empty($d['em_token']) && hash_equals((string)$d['em_token'], $tokenHash)) {
                        if (empty($d['em_exp']) || (int)$d['em_exp'] < time()) {
                            echo json_encode(['error' => 'token_expired']);
                            exit();
                        }
                        $found = $row;
                        $data = $d;
                        $mode = isset($d['em_mode']) ? $d['em_mode'] : 'add';
                        break;
                    }
                    if (!empty($d['link_token']) && hash_equals((string)$d['link_token'], $tokenHash)) {
                        if (empty($d['link_exp']) || (int)$d['link_exp'] < time()) {
                            echo json_encode(['error' => 'token_expired']);
                            exit();
                        }
                        $found = $row;
                        $data = $d;
                        $mode = 'link';
                        break;
                    }
                }
            }
            if (!$found || !$data) {
                echo json_encode(['error' => 'invalid_token']);
                exit();
            }

            if ($mode === 'link') {
                // $found = email owner (target); link_from = telegram/other account
                $toId = (int)$found['id_user'];
                $fromId = (int)($data['link_from'] ?? 0);
                if ($fromId <= 0 || $fromId === $toId) {
                    echo json_encode(['error' => 'invalid_token']);
                    exit();
                }
                if ((int)$found['act'] === 6 || (int)$found['act'] === 5) {
                    echo json_encode(['error' => 'account_disabled']);
                    exit();
                }
                HA_MergeUserBelongings($conn, $fromId, $toId);
                HA_RecycleUser($conn, $fromId);
                unset($data['link_token'], $data['link_exp'], $data['link_from']);
                $json = json_encode($data, JSON_UNESCAPED_UNICODE | JSON_UNESCAPED_SLASHES);
                $u = $conn->prepare('UPDATE user SET u_data = ? WHERE id_user = ?');
                $u->bind_param('si', $json, $toId);
                $u->execute();
                echo json_encode([
                    'ok' => true,
                    'merged' => true,
                    'id_user' => $toId + (int)$IDHM,
                    'message' => 'Accounts linked. Sign in with the email account.'
                ]);
                exit();
            }

            // add / change: pending_email on $found becomes real email
            $pending = isset($data['pending_email']) ? strtolower(trim((string)$data['pending_email'])) : '';
            if ($pending === '' || !filter_var($pending, FILTER_VALIDATE_EMAIL)) {
                echo json_encode(['error' => 'invalid_token']);
                exit();
            }
            // still free?
            $chk = $conn->prepare('SELECT id_user FROM user WHERE u_email = ? AND id_user != ? LIMIT 1');
            $uid = (int)$found['id_user'];
            $chk->bind_param('si', $pending, $uid);
            $chk->execute();
            if ($chk->get_result()->num_rows > 0) {
                echo json_encode(['error' => 'email_taken']);
                exit();
            }
            unset($data['em_token'], $data['em_exp'], $data['em_mode'], $data['pending_email']);
            $json = json_encode($data, JSON_UNESCAPED_UNICODE | JSON_UNESCAPED_SLASHES);
            $act = (int)$found['act'];
            if ($act === 0) $act = 1;
            $u = $conn->prepare('UPDATE user SET u_email = ?, u_data = ?, act = ? WHERE id_user = ?');
            $u->bind_param('ssii', $pending, $json, $act, $uid);
            $u->execute();
            echo json_encode([
                'ok' => true,
                'email' => $pending,
                'id_user' => $uid + (int)$IDHM
            ]);
            exit();
        }
        

        if ($ACT == 'logout') {
            $refreshToken = isset($JSD->refresh_token) ? (string)$JSD->refresh_token : '';
            $deviceToken  = isset($JSD->did) ? (string)$JSD->did : '';
        
            $deleted = 0;
        
            // 1) مطمئن‌ترین: فقط device_token
            if ($deviceToken !== '') {
                $stmt = $conn->prepare('DELETE FROM user_devices WHERE device_token = ?');
                $stmt->bind_param('s', $deviceToken);
                $stmt->execute();
                $deleted = $stmt->affected_rows;
            }
        
            // 2) اگر did نبود، با hash
            if ($deleted === 0 && $refreshToken !== '') {
                $hash = hash('sha256', $refreshToken);
                $stmt = $conn->prepare('DELETE FROM user_devices WHERE refresh_token_hash = ?');
                $stmt->bind_param('s', $hash);
                $stmt->execute();
                $deleted = $stmt->affected_rows;
            }
        
            echo json_encode(['ok' => true, 'deleted' => (int)$deleted]);
            exit();
        }


        if ($ACT == 'refresh_session') {
            if (!IsJWTSecretConfigured()) { echo json_encode(['error' => 'auth_not_configured']); exit(); }
        
            $refreshToken = isset($JSD->refresh_token) ? $JSD->refresh_token : '';
            $deviceToken  = isset($JSD->did) ? $JSD->did : '';
        
            if (empty($refreshToken) || empty($deviceToken)) {
                echo json_encode(['error' => 'missing_fields']);
                exit();
            }
        
            $refreshHash = hash('sha256', $refreshToken);
        
            $stmt = $conn->prepare("
                SELECT id_user
                FROM user_devices
                WHERE device_token = ? AND refresh_token_hash = ?
            ");
            $stmt->bind_param("ss", $deviceToken, $refreshHash);
            $stmt->execute();
            $result = $stmt->get_result();
        
            if ($result->num_rows === 0) {
                echo json_encode(['error' => 'invalid_session']);
                exit();
            }
        
            $row = $result->fetch_assoc();
            $id_user = (int)$row['id_user'];
        
            // وجود کاربر + متا (tmb/join در u_data)
            $userStmt = $conn->prepare("SELECT act, u_name, f_name, l_name, u_email, u_data FROM user WHERE id_user = ?");
            $userStmt->bind_param("i", $id_user);
            $userStmt->execute();
            $userResult = $userStmt->get_result();
        
            if ($userResult->num_rows === 0) {
                echo json_encode(['error' => 'invalid_session']);
                exit();
            }
        
            $userRow = $userResult->fetch_assoc();
            $act = (int)$userRow['act'];
            if ($act === 5 || $act === 6) {
                echo json_encode(['error' => 'account_disabled']);
                exit();
            }
            $meta = null;
            if (!empty($userRow['u_data'])) {
                $meta = json_decode((string)$userRow['u_data']);
            }
        
            // چرخش توکن
            $newRefreshToken = bin2hex(random_bytes(48));
            $newRefreshHash  = hash('sha256', $newRefreshToken);
            $now = time();
        
            $update = $conn->prepare("
                UPDATE user_devices
                SET refresh_token_hash = ?, last_active_at = ?
                WHERE device_token = ?
            ");
            $update->bind_param("sis", $newRefreshHash, $now, $deviceToken);
            $update->execute();
        
            $accessToken = GenerateJWT([
                'sub' => $id_user,
                'did' => $deviceToken,
                'exp' => $now + 86400
            ]);
        
            echo json_encode([
                'access_token'  => $accessToken,
                'refresh_token' => $newRefreshToken,
                'id_user'       => $id_user + $IDHM,
                'act'           => $act,
                'user_name'     => $userRow['u_name'] ?? null,
                'first_name'    => $userRow['f_name'] ?? null,
                'last_name'     => $userRow['l_name'] ?? null,
                'email'         => $userRow['u_email'] ?? null,
                'photo'         => (function() use ($userRow) {
                    if (!empty($userRow['u_data'])) {
                        $d = json_decode($userRow['u_data'], true);
                        if (is_array($d) && !empty($d['photo'])) return (string)$d['photo'];
                        if (is_array($d) && !empty($d['tmb'])) return (string)$d['tmb'];
                    }
                    return null;
                })(),
                'meta'          => $meta
            ]);
            exit();
        }
        

        if ($ACT == 'list_devices') {
        
            $id_user = GetUserIdFromAccessToken();
            if (!$id_user) {
                echo json_encode(['error' => 'unauthorized']);
                exit();
            }
        
            $currentDid = isset($JSD->did) ? $JSD->did : '';
        
            $stmt = $conn->prepare("
                SELECT device_token, device_type, device_label, ip, created_at, last_active_at
                FROM user_devices
                WHERE id_user = ?
                ORDER BY last_active_at DESC
            ");
            $stmt->bind_param("i", $id_user);
            $stmt->execute();
            $result = $stmt->get_result();
        
            $devices = [];
            while ($d = $result->fetch_assoc()) {
                $devices[] = [
                    'did'          => $d['device_token'],
                    'device_type'  => $d['device_type'],
                    'device_label' => $d['device_label'],
                    'ip'           => $d['ip'],
                    'created_at'   => (int)$d['created_at'],
                    'last_active'  => (int)$d['last_active_at'],
                    'is_current'   => ($currentDid && $d['device_token'] === $currentDid)
                ];
            }
        
            echo json_encode(['devices' => $devices]);
            exit();
        }
        

        if ($ACT == 'revoke_device') {
        
            $id_user = GetUserIdFromAccessToken();
            if (!$id_user) {
                echo json_encode(['error' => 'unauthorized']);
                exit();
            }
        
            $targetDid = isset($JSD->did) ? $JSD->did : '';
            if (empty($targetDid)) {
                echo json_encode(['error' => 'missing_device']);
                exit();
            }
        
            $stmt = $conn->prepare("DELETE FROM user_devices WHERE device_token = ? AND id_user = ?");
            $stmt->bind_param("si", $targetDid, $id_user);
            $stmt->execute();
        
            if ($stmt->affected_rows === 0) {
                echo json_encode(['error' => 'device_not_found']);
                exit();
            }
        
            echo json_encode(['ok' => true]);
            exit();
        }
 echo json_encode(['error'=>'invalid action']);exit();
}


/* Same uac action names and envelopes as Hamrahang, limited to Scorika's three types. */
if($QJS==='uac'){
 header('Content-Type: application/json; charset=utf-8');header('Cache-Control: no-store, private, max-age=0');
 if(!isset($conn)||!($conn instanceof mysqli)){echo json_encode(['error'=>'database_unavailable']);exit();}
 $id_user=GetUserIdFromAccessToken();if(!$id_user){echo json_encode(['error'=>'unauthorized']);exit();}
 $INPUT=file_get_contents('php://input');$JSD=json_decode($INPUT);$qObj=is_object($JSD)&&isset($JSD->q)?$JSD->q:null;
 if(!$qObj||!isset($qObj->a)){echo json_encode(['error'=>'invalid_payload']);exit();}
 $ACT=(string)$qObj->a;$type=isset($qObj->p)?(string)$qObj->p:'';$ids=(isset($qObj->q)&&is_array($qObj->q))?$qObj->q:[];
 if($ACT==='get_user'){
  $publicId=isset($qObj->id)?(int)$qObj->id:(isset($qObj->id_user)?(int)$qObj->id_user:(isset($JSD->id)?(int)$JSD->id:0));
  $realId=PublicIdToReal($publicId,$IDHM);
  if($realId<=0){echo json_encode(['error'=>'invalid_id']);exit();}
  $st=$conn->prepare('SELECT id_user,id_tlg,u_name,f_name,l_name,u_email,u_data,u_ref,act,tlg_photo FROM user WHERE id_user=? LIMIT 1');
  if(!$st){echo json_encode(['error'=>'db_error']);exit();}
  $st->bind_param('i',$realId);$st->execute();$row=$st->get_result()->fetch_assoc();$st->close();
  if(!$row){echo json_encode(['error'=>'not_found']);exit();}
  $data=HA_UserDataArray($row);$username=trim((string)($row['u_name']??''));$email=trim((string)($row['u_email']??''));$telegram=trim((string)($row['id_tlg']??'0'));
  if($username==='')$username=$email!==''?$email:($telegram!=='0'?$telegram:'');
  $user=[
   'id'=>(int)$row['id_user']+(int)$IDHM,'name'=>$username,
   'url'=>(string)($row['f_name']??''),'other'=>(string)($row['l_name']??''),
   'email'=>$email,'tlg'=>$telegram!=='0'?$telegram:'',
   'ref'=>(string)($row['u_ref']??''),'act'=>(int)$row['act'],
   'join'=>isset($data['join'])?(int)$data['join']:0,
   'tmb'=>!empty($data['tmb'])?(string)$data['tmb']:'',
   'ico'=>!empty($data['ico'])?(string)$data['ico']:'',
   'photo'=>!empty($data['photo'])?(string)$data['photo']:(string)($row['tlg_photo']??''),
   'des'=>!empty($data['des'])?(string)$data['des']:''
  ];
  echo json_encode(['ok'=>true,'user'=>$user],JSON_UNESCAPED_UNICODE|JSON_UNESCAPED_SLASHES);exit();
 }
 if($ACT==='get_favorites'){
  $st=$conn->prepare('SELECT item_type,item_id FROM user_favorites WHERE id_user=? ORDER BY created_at DESC');$st->bind_param('i',$id_user);$st->execute();$rs=$st->get_result();$out=['song'=>[],'book'=>[],'author'=>[]];
  while($r=$rs->fetch_assoc()){$k=ContentTypeToString((int)$r['item_type']);if($k!==null)$out[$k][]=RealIdToPublic((int)$r['item_id'],$IDHM);}
  echo json_encode(['favorites'=>$out]);exit();
 }
 if(in_array($ACT,['fav_add','fav_remove','fav_toggle'],true)){
  $itemType=ContentTypeToInt($type);if($itemType===null){echo json_encode(['error'=>'invalid_type']);exit();}
  if(count($ids)<1){echo json_encode(['error'=>'missing_id']);exit();}
  $itemId=PublicIdToReal($ids[0],$IDHM);if(!S_user_content_exists($conn,$itemType,$itemId)){echo json_encode(['error'=>'invalid_id']);exit();}
  $favorited=false;
  if($ACT==='fav_add'||$ACT==='fav_toggle'){
   $check=$conn->prepare('SELECT 1 FROM user_favorites WHERE id_user=? AND item_type=? AND item_id=? LIMIT 1');$check->bind_param('iii',$id_user,$itemType,$itemId);$check->execute();$exists=$check->get_result()->num_rows>0;
   if($ACT==='fav_add'||!$exists){$now=time();$st=$conn->prepare('INSERT IGNORE INTO user_favorites (id_user,item_type,item_id,created_at) VALUES (?,?,?,?)');$st->bind_param('iiii',$id_user,$itemType,$itemId,$now);$st->execute();$favorited=true;}
   else{$st=$conn->prepare('DELETE FROM user_favorites WHERE id_user=? AND item_type=? AND item_id=?');$st->bind_param('iii',$id_user,$itemType,$itemId);$st->execute();}
  }else{$st=$conn->prepare('DELETE FROM user_favorites WHERE id_user=? AND item_type=? AND item_id=?');$st->bind_param('iii',$id_user,$itemType,$itemId);$st->execute();}
  echo json_encode(['ok'=>true,'type'=>ContentTypeToString($itemType),'id'=>RealIdToPublic($itemId,$IDHM),'favorited'=>$favorited]);exit();
 }
 if($ACT==='sync_favorites'){
  $items=isset($qObj->items)?$qObj->items:null;if($items===null||(!is_object($items)&&!is_array($items))){echo json_encode(['error'=>'invalid_items']);exit();}
  $now=time();$added=0;$ins=$conn->prepare('INSERT IGNORE INTO user_favorites (id_user,item_type,item_id,created_at) VALUES (?,?,?,?)');
  foreach($items as $name=>$list){$t=ContentTypeToInt($name);if($t===null||!is_array($list))continue;foreach($list as $pub){$real=PublicIdToReal($pub,$IDHM);if(!S_user_content_exists($conn,$t,$real))continue;$ins->bind_param('iiii',$id_user,$t,$real,$now);$ins->execute();if($ins->affected_rows>0)$added++;}}
  $st=$conn->prepare('SELECT item_type,item_id FROM user_favorites WHERE id_user=? ORDER BY created_at DESC');$st->bind_param('i',$id_user);$st->execute();$rs=$st->get_result();$out=['song'=>[],'book'=>[],'author'=>[]];
  while($r=$rs->fetch_assoc()){$k=ContentTypeToString((int)$r['item_type']);if($k!==null)$out[$k][]=RealIdToPublic((int)$r['item_id'],$IDHM);}
  echo json_encode(['ok'=>true,'added'=>$added,'favorites'=>$out]);exit();
 }
 if($ACT==='get_history'){
  $st=$conn->prepare('SELECT item_id,played_at FROM user_history WHERE id_user=? AND item_type=0 ORDER BY played_at DESC LIMIT 50');$st->bind_param('i',$id_user);$st->execute();$rs=$st->get_result();$history=[];
  while($r=$rs->fetch_assoc())$history[]=['id'=>RealIdToPublic((int)$r['item_id'],$IDHM),'type'=>'song','at'=>(int)$r['played_at']];
  echo json_encode(['ok'=>true,'history'=>$history,'by_type'=>['song'=>$history]]);exit();
 }
 if($ACT==='sync_history'){
  $items=(isset($qObj->items)&&is_array($qObj->items))?$qObj->items:[];$st=$conn->prepare('INSERT INTO user_history (id_user,item_type,item_id,played_at) VALUES (?,0,?,?) ON DUPLICATE KEY UPDATE played_at=GREATEST(played_at,VALUES(played_at))');$upserted=0;
  foreach($items as $it){$kind=is_object($it)?(string)($it->type??'song'):(string)($it['type']??'song');if($kind!=='song')continue;$pub=is_object($it)?(int)($it->id??0):(int)($it['id']??0);$at=is_object($it)?(int)($it->at??0):(int)($it['at']??0);$real=PublicIdToReal($pub,$IDHM);if($at<=0)$at=time();if(!S_user_content_exists($conn,0,$real))continue;$st->bind_param('iii',$id_user,$real,$at);if($st->execute())$upserted++;}
  $conn->query('DELETE FROM user_history WHERE id_user='.(int)$id_user.' AND item_type=0 AND item_id NOT IN (SELECT item_id FROM (SELECT item_id FROM user_history WHERE id_user='.(int)$id_user.' AND item_type=0 ORDER BY played_at DESC LIMIT 50) keep_rows)');
  echo json_encode(['ok'=>true,'upserted'=>$upserted]);exit();
 }
 echo json_encode(['error'=>'invalid action']);exit();
}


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
/*
 * Entity endpoints.
 * "resq" means all active records; "top" and "promoted" are exact act
 * filters. List requests may pass page/per_page; numeric q1 values resolve
 * a single full entity. Keep these
 * selectors consistent across books, songs, and authors.
 */
if ($QJS === 'ep') {
    if (!isset($conn) || !($conn instanceof mysqli)) {
        S_json_response(['error' => 'database_unavailable'], 503);
    }

    if ($Page === 'book') {
        if ($Q1 === '' || $Q1 === 'resq') {
            S_json_response(S_get_books($conn, $IDHM, null, null, $PageNumber, $PageSize));
        }
        if ($Q1 === 'top' || $Q1 === 'promoted') {
            S_json_response(S_get_books($conn, $IDHM, null, $Q1 === 'top' ? 2 : 3, $PageNumber, $PageSize));
        }
        if (ctype_digit($Q1)) {
            $items = S_get_books($conn, $IDHM, ((int)$Q1) - $IDHM);
            S_json_response(isset($items[0]) ? ['book' => $items[0]] : []);
        }
        S_json_response([]);
    }

    if ($Page === 'song') {
        if ($Q1 === '' || $Q1 === 'resq') S_json_response(S_get_songs($conn, $IDHM, null, $PageNumber, $PageSize));
        if ($Q1 === 'top' || $Q1 === 'promoted') {
            S_json_response(S_get_songs($conn, $IDHM, $Q1 === 'top' ? 2 : 3, $PageNumber, $PageSize));
        }
        if (ctype_digit($Q1)) {
            $items = S_get_song($conn, $IDHM, ((int)$Q1) - $IDHM);
            S_json_response(isset($items[0]) ? ['song' => $items[0]] : []);
        }
        S_json_response([]);
    }

    if ($Page === 'author') {
        if ($Q1 === '' || $Q1 === 'resq') {
            S_json_response(S_get_author($conn, $IDHM, null, null, $PageNumber, $PageSize));
        }
        if ($Q1 === 'top' || $Q1 === 'promoted') {
            S_json_response(S_get_author($conn, $IDHM, null, $Q1 === 'top' ? 2 : 3, $PageNumber, $PageSize));
        }
        if (ctype_digit($Q1)) {
            $items = S_get_author($conn, $IDHM, ((int)$Q1) - $IDHM);
            S_json_response(isset($items[0]) ? ['author' => $items[0]] : []);
        }
        S_json_response([]);
    }

    /*
     * Unified search returns independent song, book, and author arrays.
     * Each category matches its canonical database name and localized names
     * in the corresponding *_data.names object. Active promoted/top records
     * rank first, then database ID provides a stable tie-breaker.
     */
    if ($Page === 'search') {
        $term = $Q1 !== '' ? $Q1 : $Q;
        if ($term === '') S_json_response(['q' => '', 'songs' => [], 'books' => [], 'authors' => [], 'pagination' => []]);

        $searchCategory = isset($_REQUEST['category']) ? strtolower(trim((string)$_REQUEST['category'])) : '';
        $validCategories = ['songs', 'books', 'authors'];
        if ($searchCategory !== '' && !in_array($searchCategory, $validCategories, true)) {
            S_json_response(['error' => 'invalid_search_category'], 400);
        }
        $searchPage = $PageNumber !== null ? $PageNumber : 1;
        $searchLimit = $PageSize + 1;
        $searchOffset = ($searchPage - 1) * $PageSize;
        $like = '%' . $term . '%';
        $search = ['q' => $term, 'songs' => [], 'books' => [], 'authors' => [], 'pagination' => []];
        $categoriesToFetch = $searchCategory !== '' ? [$searchCategory] : $validCategories;

        /*
         * Search pages are independent per category. Each query fetches one
         * extra row as a has-more sentinel; clients display 20 and request
         * the next page for only the active category.
         */
        foreach ($categoriesToFetch as $category) {
            if ($category === 'songs') {
                $stmt = $conn->prepare(
                    "SELECT id_song, song_name, song_data, song_act
                     FROM song
                     WHERE song_act <> 0
                       AND (song_name LIKE ?
                            OR JSON_UNQUOTE(JSON_EXTRACT(song_data, '$.names.en')) LIKE ?
                            OR JSON_UNQUOTE(JSON_EXTRACT(song_data, '$.names.fa')) LIKE ?)
                     ORDER BY song_act DESC, id_song ASC
                     LIMIT ? OFFSET ?"
                );
            } elseif ($category === 'books') {
                $stmt = $conn->prepare(
                    "SELECT id_book, book_name, book_data, book_act
                     FROM book
                     WHERE book_act <> 0
                       AND (book_name LIKE ?
                            OR JSON_UNQUOTE(JSON_EXTRACT(book_data, '$.names.en')) LIKE ?
                            OR JSON_UNQUOTE(JSON_EXTRACT(book_data, '$.names.fa')) LIKE ?)
                     ORDER BY book_act DESC, id_book ASC
                     LIMIT ? OFFSET ?"
                );
            } else {
                $stmt = $conn->prepare(
                    "SELECT id_author, author_name, author_data, author_act
                     FROM author
                     WHERE author_act <> 0
                       AND (author_name LIKE ?
                            OR JSON_UNQUOTE(JSON_EXTRACT(author_data, '$.names.en')) LIKE ?
                            OR JSON_UNQUOTE(JSON_EXTRACT(author_data, '$.names.fa')) LIKE ?)
                     ORDER BY author_act DESC, id_author ASC
                     LIMIT ? OFFSET ?"
                );
            }

            if (!$stmt) S_json_response(['error' => 'search_query_failed'], 500);
            $stmt->bind_param('sssii', $like, $like, $like, $searchLimit, $searchOffset);
            if (!$stmt->execute()) { $stmt->close(); S_json_response(['error' => 'search_query_failed'], 500); }

            $result = $stmt->get_result();
            $rows = [];
            while ($row = $result->fetch_assoc()) $rows[] = $row;
            $stmt->close();

            $hasMore = count($rows) > $PageSize;
            if ($hasMore) array_pop($rows);

            foreach ($rows as $row) {
                if ($category === 'songs') {
                    $item = S_song_summary($row, $IDHM);
                    unset($item['xml'], $item['xmls'], $item['lrc'], $item['ins']);
                    $search['songs'][] = $item;
                } elseif ($category === 'books') {
                    $search['books'][] = S_book_summary($row, $IDHM, $conn);
                } else {
                    $search['authors'][] = S_author_summary($row, $IDHM);
                }
            }

            $search['pagination'][$category] = [
                'page' => $searchPage,
                'per_page' => $PageSize,
                'has_more' => $hasMore
            ];
        }

        S_json_response($search);
    }
}

/*
 * Unknown/non-JSON requests are intentionally not handled here.
 * Control returns to index.php so its normal web-app shell can be rendered.
 */
/* Non-JSON page requests continue into the HTML shell in index.php. */
