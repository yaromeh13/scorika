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
?>