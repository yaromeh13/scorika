<?php
/*
 * Scorika JSON API
 *
 * This file is the public API entry point. The database connection file is
 * intentionally kept on the hosting server and is not part of the repository.
 */

if (!defined('S_BOOT')) {
    define('S_BOOT', 1);
}

header('Content-Type: application/json; charset=utf-8');
header('X-Content-Type-Options: nosniff');

require_once __DIR__ . '/head_inc.php';
require_once __DIR__ . '/db.php';
require_once __DIR__ . '/auth.php';

$Page = isset($_GET['p']) ? strtolower(trim((string)$_GET['p'])) : '';
$QJS = isset($_REQUEST['_qjs']) ? (string)$_REQUEST['_qjs'] : '';
$Q = isset($_REQUEST['q']) ? $_REQUEST['q'] : '';
$Q1 = isset($_REQUEST['q1']) ? $_REQUEST['q1'] : '';
$Q2 = isset($_REQUEST['q2']) ? $_REQUEST['q2'] : '';
$SQ = isset($_REQUEST['sq']) ? $_REQUEST['sq'] : 'result';
$T = isset($_REQUEST['t']) ? strtolower(trim((string)$_REQUEST['t'])) : '';
$ARTIST = isset($_REQUEST['artist']) ? strtolower((string)$_REQUEST['artist']) : '';
$IDHM = 11210700;

/*
 * SMTP settings are retained from the existing API bootstrap.
 * Credentials remain empty here and must be configured privately on the host.
 */
$S_SMTP = array(
    'enabled' => true,
    'host' => 'mail.scorika.ir',
    'port' => 587,
    'user' => '',
    'pass' => '',
    'secure' => 'tls',
    'from' => 'noreply@scorika.ir',
    'from_name' => 'Scorika',
    'timeout' => 20
);

function s_api_send($data, $statusCode) {
    http_response_code($statusCode);
    echo json_encode($data, JSON_UNESCAPED_UNICODE | JSON_UNESCAPED_SLASHES);
    exit;
}

function s_api_thumb_data($json) {
    $data = json_decode((string)$json);
    if (!$data || !isset($data->tmb) || !is_array($data->tmb)) {
        return array(null, array());
    }
    return array(isset($data->tmb[0]) ? $data->tmb[0] : null, $data->tmb);
}

function s_api_book_item($row, $idOffset) {
    list($thumb, $pictures) = s_api_thumb_data(isset($row['book_data']) ? $row['book_data'] : '');
    $item = array(
        'id' => (int)$row['id_book'] + $idOffset,
        'url' => str_replace(' ', '_', strtolower((string)$row['book_en'])),
        'name' => ucwords((string)$row['book_en']),
        'name_fa' => $row['book_fa'],
        'thumb' => $thumb,
        'pic' => $pictures
    );
    if ((int)$row['book_act'] === 2) {
        $item['top'] = true;
    }
    return $item;
}

function s_api_song_item($row, $idOffset) {
    list($thumb, $pictures) = s_api_thumb_data(isset($row['song_data']) ? $row['song_data'] : '');
    $item = array(
        'id' => (int)$row['id_song'] + $idOffset,
        'url' => str_replace(' ', '_', strtolower((string)$row['song_en'])),
        'name' => ucwords((string)$row['song_en']),
        'name_fa' => $row['song_fa'],
        'thumb' => $thumb,
        'pic' => $pictures
    );
    if (isset($row['song_act']) && (int)$row['song_act'] === 2) {
        $item['top'] = true;
    }
    return $item;
}

function s_api_get_book($conn, $externalId, $idOffset) {
    $internalId = (int)$externalId - $idOffset;
    if ($internalId <= 0) {
        return null;
    }

    $stmt = $conn->prepare('SELECT * FROM book WHERE id_book = ? AND book_act != 0 LIMIT 1');
    if (!$stmt) {
        throw new RuntimeException('Database query could not be prepared.');
    }
    $stmt->bind_param('i', $internalId);
    if (!$stmt->execute()) {
        throw new RuntimeException('Database query failed.');
    }
    $result = $stmt->get_result();
    $row = $result ? $result->fetch_assoc() : null;
    $stmt->close();

    if (!$row) {
        return null;
    }

    $book = s_api_book_item($row, $idOffset);
    $book['song'] = array();

    $stmt = $conn->prepare('SELECT * FROM song WHERE id_book = ? AND song_act != 0');
    if (!$stmt) {
        throw new RuntimeException('Database query could not be prepared.');
    }
    $stmt->bind_param('i', $internalId);
    if (!$stmt->execute()) {
        throw new RuntimeException('Database query failed.');
    }
    $result = $stmt->get_result();
    if ($result) {
        while ($songRow = $result->fetch_assoc()) {
            $book['song'][] = s_api_song_item($songRow, $idOffset);
        }
    }
    $stmt->close();

    return array($book);
}

function s_api_get_song($conn, $externalId, $idOffset) {
    $internalId = (int)$externalId - $idOffset;
    if ($internalId <= 0) {
        return null;
    }

    $stmt = $conn->prepare('SELECT * FROM song WHERE id_song = ? AND song_act != 0 LIMIT 1');
    if (!$stmt) {
        throw new RuntimeException('Database query could not be prepared.');
    }
    $stmt->bind_param('i', $internalId);
    if (!$stmt->execute()) {
        throw new RuntimeException('Database query failed.');
    }
    $result = $stmt->get_result();
    $row = $result ? $result->fetch_assoc() : null;
    $stmt->close();

    if (!$row) {
        return null;
    }

    $song = s_api_song_item($row, $idOffset);
    $song['xml'] = isset($row['song_xml']) ? $row['song_xml'] : null;

    $bookId = isset($row['id_book']) ? (int)$row['id_book'] : 0;
    if ($bookId > 0) {
        $song['book'] = s_api_get_book($conn, $bookId + $idOffset, $idOffset);
    }

    return array($song);
}

try {
    if (!isset($conn) || !($conn instanceof mysqli)) {
        s_api_send(array('error' => 'Database connection is unavailable.'), 500);
    }

    if ($Page === 'book') {
        if ($Q1 !== '' && ctype_digit((string)$Q1)) {
            $data = s_api_get_book($conn, $Q1, $IDHM);
            s_api_send($data, 200);
        }

        $books = array();
        $result = $conn->query('SELECT * FROM book WHERE book_act != 0');
        if (!$result) {
            throw new RuntimeException('Book query failed.');
        }
        while ($row = $result->fetch_assoc()) {
            $books[] = s_api_book_item($row, $IDHM);
        }
        s_api_send($books, 200);
    }

    if ($Page === 'song') {
        if ($Q1 !== '' && ctype_digit((string)$Q1)) {
            $data = s_api_get_song($conn, $Q1, $IDHM);
            s_api_send($data, 200);
        }

        $songs = array();
        $result = $conn->query('SELECT * FROM song WHERE song_act != 0');
        if (!$result) {
            throw new RuntimeException('Song query failed.');
        }
        while ($row = $result->fetch_assoc()) {
            $songs[] = s_api_song_item($row, $IDHM);
        }
        s_api_send($songs, 200);
    }

    if ($Page === 'search') {
        $books = array();
        $result = $conn->query('SELECT * FROM book WHERE book_act != 0');
        if (!$result) {
            throw new RuntimeException('Search query failed.');
        }
        while ($row = $result->fetch_assoc()) {
            $books[] = s_api_book_item($row, $IDHM);
        }
        s_api_send($books, 200);
    }

    s_api_send(array('error' => 'Unsupported API request.'), 400);

} catch (Throwable $error) {
    error_log('Scorika API error: ' . $error->getMessage());
    s_api_send(array('error' => 'The request could not be completed.'), 500);
}
