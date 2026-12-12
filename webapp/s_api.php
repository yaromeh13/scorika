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
 * song_data.typ=2 is exposed as podcast; XML, lyrics, instrument IDs and
 * localized names are preserved for the full song record.
 */
function S_song_summary($row, $idOffset) {
    $data=S_decode_data($row['song_data']); $name=(string)$row['song_name'];
    $names=isset($data['names'])&&is_array($data['names'])?$data['names']:[];
    $xml=isset($data['xml'])&&is_array($data['xml'])?array_values($data['xml']):[];
    $lrc=isset($data['lrc'])&&is_array($data['lrc'])?array_values($data['lrc']):[];
    $ins=isset($data['ins'])&&is_array($data['ins'])?array_values(array_map('intval',$data['ins'])):[];
    $meta=['act'=>(int)$row['song_act'],'type'=>(isset($data['typ'])&&(int)$data['typ']===2)?'podcast':'song'];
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
