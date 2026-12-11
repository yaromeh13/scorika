<?php

    if (!defined('S_BOOT')) {
        http_response_code(403);
        exit;
    }
    
    // request
    $Page   = isset($_REQUEST['p'])     ? strtolower((string)$_REQUEST['p']) : '';
    $QJS    = isset($_REQUEST['_qjs'])  ? (string)$_REQUEST['_qjs']          : '';
    $Q      = isset($_REQUEST['q'])     ? $_REQUEST['q']                     : '';
    $Q1     = isset($_REQUEST['q1'])    ? $_REQUEST['q1']                    : '';
    $Q2     = isset($_REQUEST['q2'])    ? $_REQUEST['q2']                    : '';
    $SQ     = isset($_REQUEST['sq'])    ? $_REQUEST['sq']                    : 'result';
    $T      = isset($_REQUEST['t'])     ? strtolower(trim((string)$_REQUEST['t'])) : '';
    $ARTIST = isset($_REQUEST['artist'])? strtolower($_REQUEST['artist']): '';

    $IDHM = 11210700;
    
    /**
     * SMTP config — fill host/user/pass on the server for real delivery.
     * If enabled=false or host empty → falls back to PHP mail().
     */
     
    $S_SMTP = [
        'enabled'   => true,
        'host'      => 'mail.scorika.ir',
        'port'      => 587,
        'user'      => '',
        'pass'      => '',
        'secure'    => 'tls', // tls | ssl | ''
        'from'      => 'noreply@scorika.ir',
        'from_name' => 'Scorika',
        'timeout'   => 20,
    ];
    
    
    
    //    $TLGRM_Param = $_GET["tgWebAppStartParam"];//tgWebAppData
    //    echo  'startapp'.$_GET["startapp"].'<br><br>';
    //    echo 'st param '.$TLGRM_Param.'<br><br>';
    //    echo $_SERVER['REQUEST_URI'];

    // Preserve the same pretty-URL JSON landing routes used by the web app:
    // /book/{id}/... , /song/{id}/... and /search/{query}.
    if ($Page === '') {
        $path = parse_url(isset($_SERVER['REQUEST_URI']) ? $_SERVER['REQUEST_URI'] : '/', PHP_URL_PATH);
        $segments = explode('/', trim((string)$path, '/'));
        if (isset($segments[0]) && $segments[0] !== '') {
            $Page = strtolower(rawurldecode($segments[0]));
        }
        if ($Q1 === '' && isset($segments[1])) {
            $Q1 = rawurldecode($segments[1]);
        }
    }

    // Pretty detail URLs may include a readable slug after the numeric ID.
    // Keep only the first path segment so Book/Song detail routes reach BOK()/SNG().
    if (($Page === 'book' || $Page === 'song') && is_string($Q1) && strpos($Q1, '/') !== false) {
        $Q1 = explode('/', trim($Q1, '/'), 2)[0];
    }

    // Existing Scorika page-data and JSON response logic, moved intact
    // from index.php so normal page requests continue to render the HTML shell.
function EXP_JS($OBJ){
        echo json_encode(($OBJ)?$OBJ:null);
        exit();
    }
    
    function BOK($Q1,$AA){
        
        global $conn,$IDHM;
        $id_book = $Q1-$IDHM;
        $books_obj = [];
        $sql_book = "SELECT * FROM book WHERE id_book='$id_book' AND book_act != 0";
            $result_book = $conn->query($sql_book);
            if ($result_book->num_rows > 0) {
                $row_book = $result_book->fetch_assoc();
                $ARR_book = new stdclass();
                $book_data = json_decode($row_book['book_data']);
                
                $ARR_book->id = $Q1;
                $ARR_book->url = str_replace(' ','_',strtolower($row_book["book_en"]));
                $ARR_book->name = ucwords($row_book["book_en"]);
                $ARR_book->name_fa = $row_book["book_fa"];
                $ARR_book->thumb = $book_data->tmb[0];
                $ARR_book->pic = $book_data->tmb;
                $ARR_book->song = [];
                $books_obj[] = $ARR_book;
                
                $sql_song = "SELECT * FROM song WHERE id_book='$id_book' AND song_act !=0 ";
                $result_song = $conn->query($sql_song);
                if ($result_song->num_rows > 0) {
                    while($row_song = $result_song->fetch_assoc()) {
                        
                        $ARR_song = new stdclass();
                        $Album_url = str_replace(' ','_',strtolower($row_song["song_en"]));
                        $ARR_song->id = $row_song["id_song"]+$IDHM;;
                        $ARR_song->url = $Album_url;      
                        $ARR_song->name = ucwords($row_song["song_en"]); 
                        $ARR_song->name_fa = $row_song["song_fa"];

                        $ARR_book->song[] = $ARR_song;
                    }
                }
 
            }
        return ($books_obj)?$books_obj:null;
    }
    
    if ($Page && $Page=="book") {
        
        if(!is_numeric($Q1)){
            $QACT = null;
            switch ($Q1) {
                case 'lib':
                    $QACT = 'book.book_act = 2';
                case 'resq':
                    $QACT = 'book.book_act != 0';
                    break;
                    break;
                default: $QACT = 'book.book_act != 0';
                    break;
            }
          
            $sql_book = "SELECT * FROM book WHERE $QACT ";
            $result_book = $conn->query($sql_book);
            if ($result_book->num_rows > 0) {
                
                while($row_book = $result_book->fetch_assoc()) {    // print_r($row_song);
                    $ARR_book = new stdclass();
                    $book_data = json_decode($row_book['book_data']);
                    
                    $ARR_book->id = $row_book["id_book"]+$IDHM;;
                    $ARR_book->url = str_replace(' ','_',strtolower($row_book["book_en"]));
                    $ARR_book->name = ucwords($row_book["book_en"]);
                    $ARR_book->name_fa = $row_book["book_fa"];
                    $ARR_book->thumb = $book_data->tmb[0];
                    $ARR_book->pic = $book_data->tmb;
                    if($row_book["book_act"] == 2){$ARR_book->top = true;}
              //      $ARR_book->lyric = $book_data->lrc;
                    
                    // Book Thumb
    
                    $books_obj[] = $ARR_book;
                }
            } 
        }else{
            $books_obj = BOK($Q1,'');
        }
        if($QJS=='ep'){
            EXP_JS($books_obj);
        }    

    }
    
    function SNG($Q1){
        
        global $conn,$IDHM;
        $id_song = $Q1-$IDHM;
        $song_obj = [];
        $sql_song = "SELECT * FROM song WHERE id_song='$id_song' AND song_act != 0";
            $result_song = $conn->query($sql_song);
            if ($result_song->num_rows > 0) {
                $row_song = $result_song->fetch_assoc();
                $ARR_EX = new stdclass();
                $song_data = json_decode($row_song['song_data']);
                
                $ARR_EX->id = $Q1;
                $ARR_EX->url = str_replace(' ','_',strtolower($row_song["song_en"]));
                $ARR_EX->name = ucwords($row_song["song_en"]);
                $ARR_EX->name_fa = $row_song["song_fa"];
                $ARR_EX->xml = $row_song["song_xml"];
                if($song_data){
                    $ARR_EX->thumb = $song_data->tmb[0];
                    $ARR_EX->pic = $song_data->tmb;
                }
                
                $song_obj[] = $ARR_EX;
                
                $id_book = $row_song["id_book"];
                if($id_book){
                    $books_obj = BOK($id_book+$IDHM,'');
                    $ARR_EX->book = $books_obj;
                }
            }
        return $song_obj;
    }
    
    if ($Page && $Page=="song") {
        
        // /song is an intentionally empty landing route for now.
        // Do not run the legacy library query when no route key is supplied.
        $songs_obj = [];
        
        if ($Q1 === '') {
            // Keep the landing page empty until the song library is implemented.
        } elseif (!is_numeric($Q1)){
            $QACT = null;
            switch ($Q1) {
                case 'lib':
                    $QACT = 'song.song_act = 2';
                case 'resq':
                    $QACT = 'song.song_act != 0';
                    break;
                default: // LIB
                    break;
            }
          
            $sql_song = "SELECT * FROM song WHERE $QACT ";
            $result_book = $conn->query($sql_song);
            if ($result_book->num_rows > 0) {
                
                while($row_book = $result_book->fetch_assoc()) {    // print_r($row_song);
                    $ARR_book = new stdclass();
                    $book_data = json_decode($row_book['book_data']);
                    
                    $ARR_book->id = $row_book["id_book"]+$IDHM;;
                    $ARR_book->url = str_replace(' ','_',strtolower($row_book["book_en"]));
                    $ARR_book->name = ucwords($row_book["book_en"]);
                    $ARR_book->name_fa = $row_book["book_fa"];
                    $ARR_book->thumb = $book_data->tmb[0];
                    $ARR_book->pic = $book_data->tmb;
                    if($row_book["book_act"] == 2){$ARR_book->top = true;}
              //      $ARR_book->lyric = $book_data->lrc;
                    
                    // Book Thumb
    
                    $books_obj[] = $ARR_book;
                }
            } 
        }else{
            $songs_obj = SNG($Q1);
        }
        if($QJS=='ep'){
            EXP_JS($songs_obj);
        }    

    }
    
    if ($Page=="search") {

        $sql_book = "SELECT * FROM book WHERE book_act != 0 ";
        $result_book = $conn->query($sql_book);
        if ($result_book->num_rows > 0) {
            
            while($row_book = $result_book->fetch_assoc()) {    // print_r($row_song);
                $ARR_book = new stdclass();
                $book_data = json_decode($row_book['book_data']);
                
                $ARR_book->id = $row_book["id_book"]+$IDHM;;
                $ARR_book->url = str_replace(' ','_',strtolower($row_book["book_en"]));
                $ARR_book->name = ucwords($row_book["book_en"]);
                $ARR_book->name_fa = $row_book["book_fa"];
                $ARR_book->thumb = $book_data->tmb[0];
                $ARR_book->pic = $book_data->tmb;
                if($row_book["book_act"] == 2){$ARR_book->top = true;}
          //      $ARR_book->lyric = $book_data->lrc;
                
                // Book Thumb

                $books_obj[] = $ARR_book;
            }
        } 

        if($QJS=='ep'){
            echo json_encode($books_obj);
            exit();
        }    

    }

?>