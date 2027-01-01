<?php
    define('S_BOOT', 1);
    include_once __DIR__ . '/head_inc.php';
    require_once __DIR__ . '/db.php';
    require_once __DIR__ . '/auth.php';
    require_once __DIR__ . '/int/s_api.php'; /*dont change this address*/
?>
<html xmlns="http://www.w3.org/1999/xhtml" >
<head>
<meta http-equiv="content-type" content="text/html; charset=utf-8" />
<meta charset="utf-8">
<style type="text/css">
/* Base application styles. */

/* ---------------------------------------------------------
   0. MINIMAL RESET (prerequisite for layout)
   box-sizing: IE8+, Chrome 10+, Safari 5.1+ — safe for 2013 TVs
   --------------------------------------------------------- */
*,
*::before,
*::after {
    -webkit-box-sizing: border-box;
    -moz-box-sizing: border-box;
    box-sizing: border-box;
}

/* ---------------------------------------------------------
   1. HTML / BODY — solid base (works without tv.css)
   height:100% chain for full-screen TV shells (avoid vh alone)
   --------------------------------------------------------- */
html, body {
    display: block;
    margin: 0 !important;
    padding: 0 !important;
    overflow: hidden;
}

body {
    cursor: default;
    font-family: Arial, Helvetica, sans-serif;
    font-size: 16px;
    font-weight: normal;
    line-height: 1.5;
    color: #ffffff;
}

a {
    color: #ffffff;
    text-decoration: none;
}

h1, h2, h3, h4, h5, h6,
.h1, .h2, .h3, .h4, .h5, .h6 {
    margin-top: 0;
    margin-bottom: 0.5rem;
    font-weight: 500;
    line-height: 1.2;
}
/* Initial App Splash */
#app-splash {
    position: fixed;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    background: #1c1b21;
    z-index: 999999;
    text-align: center;
    -webkit-transition: opacity 0.7s ease, visibility 0s linear 0.7s;
    transition: opacity 0.7s ease, visibility 0s linear 0.7s;
}

#app-splash img {
    position: absolute;
    top: 50%;
    left: 50%;
    width: 260px;
    height: auto;
    margin-left: -130px;
    margin-top: -90px;
}
#app-splash svg {
    position: absolute;
    top: 50%;
    left: 50%;
    width: 260px;
    height: auto;
    margin-left: -130px;
    margin-top: -90px;
}
#app-splash svg {
    color: #ffffff;
    fill: currentColor;
}

#app-splash.splash-hide {
    opacity: 0;
    visibility: hidden;
}

/* Account settings — visual language aligned with Hamrahang settings. */
.account-settings-page { display:block; width:100%; overflow:auto; padding:24px 16px 90px; }
.account-settings-page .section-carousel-container { width:100%; }
.account-settings-page .setting-tabs { display:block; width:100%; padding:0 16px; white-space:nowrap; }
.account-settings-page .setting-tabs .item { display:inline-block; vertical-align:middle; width:100px; height:100px; margin:0 20px 0 0; padding:7px; color:#fff; background:#000; text-align:center; }
.account-settings-page .setting-tabs .item.active { background:#800000; color:#fff; }
.account-settings-page .setting-tabs .item .icon { height:60px; line-height:60px; font-size:28px; }
.account-settings-page .setting-content { width:100%; padding:16px 32px; }
.account-settings-page .setting-title { font-size:16px; font-weight:bold; color:#fff; padding:10px 0 15px; border-bottom:1px solid #444; }
.account-settings-page .setting-item { position:relative; min-height:45px; line-height:45px; padding:0 10px; margin-top:5px; color:#fff; border-radius:4px; cursor:pointer; }
.account-settings-page .setting-item:hover, .account-settings-page .setting-item:focus { background:#a70007; outline:none; }
.account-settings-page .setting-toggle { position:absolute; right:10px; top:9px; width:50px; height:26px; background:#555; border-radius:13px; transition:background .2s ease; }
.account-settings-page .setting-toggle > span { position:absolute; top:3px; left:3px; width:20px; height:20px; background:#fff; border-radius:50%; transition:left .2s ease; }
.account-settings-page .setting-toggle.on { background:#0078D4; }
.account-settings-page .setting-toggle.on > span { left:27px; }
.account-setting-description { max-width:680px; padding:8px 10px; color:#999; font-size:14px; line-height:1.6; }
.paging-button { display:block; width:calc(100% - 10px); min-height:44px; margin:12px 5px 18px; padding:8px 16px; border:0; border-radius:6px; background:#800000; color:#fff; font:inherit; cursor:pointer; }
.paging-button:disabled { opacity:.6; cursor:default; }

/* Account and local user-data panels. */
.hm-account-shell{width:100%;max-width:900px;margin:0 auto;padding:12px;box-sizing:border-box}
.hm-account-card{background:#17191f;border:1px solid rgba(255,255,255,.1);border-radius:14px;padding:16px;margin:0 0 14px}
.hm-account-card h2,.hm-account-card h3{margin:0 0 12px;color:#fff}
.hm-account-form{display:flex;flex-direction:column;gap:10px;max-width:520px}
.hm-account-form .input{width:100%;min-height:44px;box-sizing:border-box}
.hm-account-message{display:none;padding:10px 12px;border-radius:8px;background:#242832;color:#fff;font-size:14px}
.hm-account-message.is-error{display:block;background:#3a2024;color:#ffb8bf}
.hm-account-message.is-ok{display:block;background:#1d3428;color:#b9f4c9}
.hm-account-actions{display:flex;flex-wrap:wrap;gap:8px;margin-top:12px}
.hm-account-actions .btn{width:auto;min-width:120px;padding:9px 14px}
.hm-account-meta{color:#aaa;font-size:13px;overflow-wrap:anywhere}
.hm-account-list{display:flex;flex-direction:column;gap:8px}
.hm-account-list-row{display:flex;align-items:center;justify-content:space-between;gap:10px;padding:9px 0;border-bottom:1px solid rgba(255,255,255,.08)}
.hm-account-list-row:last-child{border-bottom:0}
.hm-account-list-row a{min-width:0;overflow-wrap:anywhere}
.hm-account-list-row button{flex:0 0 auto}
.hm-synth-placeholder{border:1px dashed rgba(255,255,255,.2);border-radius:10px;padding:18px;color:#999;text-align:center}
.hm-favorite-button{display:inline-flex;align-items:center;justify-content:center;gap:7px;margin:12px 0;padding:9px 14px;border:1px solid rgba(255,255,255,.2);border-radius:20px;background:#17191f;color:#fff;cursor:pointer}
.hm-favorite-button.is-active{border-color:#d94d65;color:#ff9caf}
.hm-auth-switch{display:flex;gap:14px;flex-wrap:wrap;font-size:14px;color:#bbb}
.hm-auth-switch button,.hm-auth-link{border:0;background:none;color:#b8c8ff;text-decoration:underline;cursor:pointer;padding:4px 0}
</style>
	<meta id="viewport" name="viewport" content="width=device-width, user-scalable=no, initial-scale=1.0, minimum-scale=1, maximum-scale=1">
    <meta name="theme-color" content="#070707"/>
    <meta name="cleartype" content="on">
    <meta property="og:title" content="Scorika">
    <meta name="cdn-site-verification" content="QPGJ6m9CCdnJiS"/>
	<title>Scorika</title>
    <script>
        window.HM_MODERN_CSS_READY = false;
        window.HM_APP_READY = false;
        window.HM_SPLASH_REMOVED = false;
    </script>
    <link href="/base.css" rel="stylesheet" type="text/css" />
    <link href="/fonts.css" rel="stylesheet" type="text/css" />
    <link id="mainStylesheet" href="/main.css?1.15" rel="stylesheet" type="text/css"
          onload="window.HM_MODERN_CSS_READY = true; if (window.HM_RemoveSplash) window.HM_RemoveSplash();" />
    <script src="/js/telegram-web-app.js?v=8.0"></script>
	<!-- Telegram.js -->	
	<script src="/js/Base64binary.js"></script>
	<!-- midi.js css -->
	
	<!-- <script src="https://cdn.jsdelivr.net/npm/vexflow@5.0.0-beta.0/build/cjs/vexflow.js"></script> -->
    <script src="/js/vexflow.js"></script>
    <script type="text/javascript">
    /* JSON helper — native when present; ES3 fallback for Maple (no JSON global) */
    (function (g) {
        function quoteStr(s) {
            return '"' + String(s)
                .replace(/\\/g, '\\\\')
                .replace(/"/g, '\\"')
                .replace(/\r/g, '\\r')
                .replace(/\n/g, '\\n')
                .replace(/\t/g, '\\t')
                + '"';
        }
    
        function stringifyJSON(value) {
            var i, k, out, t;
            if (typeof JSON !== 'undefined' && typeof JSON.stringify === 'function') {
                try { return JSON.stringify(value); } catch (e0) {}
            }
            if (value === null) { return 'null'; }
            t = typeof value;
            if (t === 'number') { return isFinite(value) ? String(value) : 'null'; }
            if (t === 'boolean') { return value ? 'true' : 'false'; }
            if (t === 'string') { return quoteStr(value); }
            if (t === 'object') {
                if (Object.prototype.toString.call(value) === '[object Array]') {
                    out = [];
                    for (i = 0; i < value.length; i++) {
                        out.push(stringifyJSON(value[i]) || 'null');
                    }
                    return '[' + out.join(',') + ']';
                }
                out = [];
                for (k in value) {
                    if (Object.prototype.hasOwnProperty.call(value, k) &&
                        typeof value[k] !== 'undefined' &&
                        typeof value[k] !== 'function') {
                        out.push(quoteStr(k) + ':' + stringifyJSON(value[k]));
                    }
                }
                return '{' + out.join(',') + '}';
            }
            return undefined;
        }
    
        function parseJSON(text) {
            var s;
            if (text == null || text === '') { return null; }
            if (typeof JSON !== 'undefined' && typeof JSON.parse === 'function') {
                return JSON.parse(text);
            }
            s = String(text);
            /* Crockford-style sanity check then Function (trusted API body only) */
            if (/^[\],:{}\s]*$/.test(
                s.replace(/\\(?:["\\\/bfnrt]|u[0-9a-fA-F]{4})/g, '@')
                 .replace(/"[^"\\\n\r]*"|true|false|null|-?\d+(?:\.\d*)?(?:[eE][+\-]?\d+)?/g, ']')
                 .replace(/(?:^|:|,)(?:\s*\[)+/g, '')
            )) {
                return (new Function('return (' + s + ');'))();
            }
            throw new Error('parseJSON: invalid JSON');
        }
    
        g.parseJSON = parseJSON;
        g.stringifyJSON = stringifyJSON;
    })(typeof window !== 'undefined' ? window : this);
</script>
<style>	
    .margin-top-15{
        margin-top: 15px;
        }
    .friends-button {
        bottom: 70px;
        z-index: 20;
    }

    .friends-button-inner {
        align-items: center;
        display: flex;
        margin: 0 auto;
        max-width: 768px;
    }
    .pulse {
        animation: pulse-animation 1s ease-in-out infinite !important;
    }

    .friends-button-inner .is-invite {
        background: #fff;
        color: #000;
        flex: 1 1 auto;
    }

    .button-default {
        border-radius: 8px;
        font-size: 18px;
        font-weight: 700;
        min-height: 60px;
        padding: 0 6px;
    }

    .button-primary {
        background: #5550ff;
        color: #fff;
    }


    .button {
        border: none;
        box-shadow: none;
        cursor: pointer;
        font-family: inherit;
        outline: none;
        transition: all .25s ease;
        -webkit-transition: all .25s ease;
        -webkit-tap-highlight-color: transparent;
        align-items: center;
        display: flex;
        justify-content: center;
        position: relative;
        -webkit-user-select: none;
        -moz-user-select: none;
        user-select: none;
        width: 100%;
    }

    .button-copy {
        background: #fff;
        color: #000;
    }

    .button-primary {
        background: #5550ff;
        color: #fff;
    }

    .friends-button-inner .is-copy {
        flex: 0 0 60px;
        margin-left: 6px;
    }
    .icon.is-32 {
        height: 32px;
        width: 32px;
    }


    .icon {
        align-items: center;
        display: flex;
        justify-content: center;
    }

    .friends-button-inner .is-copy svg {
        fill: black;
        margin-left: 0;
    }


    .icon svg {
        height: 100%;
        width: 100%;
    }



    .rotate-warning {
        position: fixed;
        inset: 0;
        background: #070707;
        color: #fff;
        display: none;
        align-items: center;
        justify-content: center;
        text-align: center;
        z-index: 9999;
    }

    #phone-menu{
        display: flex;
        width: 100%;
        overflow: hidden;
        padding: 4px;
        align-items: center;
        flex-wrap: wrap;
    }

    .icon-btn{
        background: none;
        border: none;
        color: #fff;
        cursor: pointer;

        width: 56px;   /* قابل تنظیم */
    }

    .icon-btn-image{
        font-size: 30px;
        display: flex;
        align-items: center;
        justify-content: center;
    }

    .icon-btn-image svg,
    .icon-btn-image img{
        width: 100%;
        height: 100%;
        fill: currentColor;
    }

    .icon-btn-label{
        font-size: 10px;
        line-height: 1;
        white-space: nowrap;
        opacity: .85;
    }

    .content-phone{
        position: relative;
        display: block;
        min-height: 0;
        align-items: center;
        justify-content: center;
        width: 100%;
        height: 100%;
        padding: 40px 6px 70px 6px;
        display: flex;
        overflow: auto;
    }
    .desk-home{
        width: 100%;
        height: 100%;
        display: flex;
    }
    .phone-home{
        display: none;
        padding: 0;
        width: 100%;
    }

    .phone-home h2{
        width: 100%;
        font-size: 16px;
        text-align: center;
        text-align: -webkit-center;
    }

    .top-box{
        padding-top: 6px;
    }

    .thumb-box{
        display: flex;
        flex-direction: row;
        align-items: center;
    }

    .thumb-book, .info-book {
        flex: 1;
    }

    .thumb-book {
        border-radius: 10px;
        position: relative;
        background: #000;
        overflow: hidden;
        box-shadow: 0 6px 14px rgba #0000008c (0, 0, 0, 0.55), 0 0 0 1px rgba(255, 255, 255, 0.04);
    }
    .info-book {
        padding:0 5px;
    }

    .bot-box {
        height: auto;
        padding-bottom: 70px;
    }

    .content-phone .item-container {
        position: relative;
        height: auto;    
        top: auto;
        bottom: auto;
        left: auto;
        right: auto;
    }

    .content-phone .sreach-container {
    position: sticky;
    top: 0px;
    padding-top: 5px;
    z-index: 10;
    background: #000; /* خیلی مهم که زیرش معلوم نشه */
    }



    #phone-menu .app-bar-item {
        align-items: center;
        color: #fff;
        display: flex;
        flex: 1 1;
        flex-direction: column;
        font-size: 16px;
        height: auto;
        justify-content: center;
        padding: 0px;
        position: relative;

    }

    #phone-menu .app-bar-item-image {
        align-items: center;
        display: flex;
        height: 34px;
        justify-content: center;
        margin-bottom: 5px;
        position: relative;
        width: 34px;
    }

    /* =========================
    SEARCH OVERLAY (APP MODE)
    ========================= */

    #search {
        position: fixed;
        inset: 0;
        background: #000;
        z-index: 9999;
        display: none;
        color: #fff;
        font-family: inherit;
    }

    /* ---------- Header ---------- */

    .search-header {
        display: flex;
        align-items: center;
        gap: 12px;
        padding: 16px 18px;
        border-bottom: 1px solid rgba(255,255,255,0.08);
    }

    /* Close button (left) */
    .search-close {
    }

    .search-close:active {
        transform: scale(0.95);
    }

    /* Input */
    .search-input {
        flex: 1;
        height: 40px;
        background: #111;
        border: 1px solid rgba(255,255,255,0.15);
        border-radius: 8px;
        color: #fff;
        padding: 0 12px;
        font-size: 15px;
        outline: none;
    }

    .search-input::placeholder {
        color: rgba(255,255,255,0.4);
    }

    /* Button */
    .search-btn {
        height: 40px;
        padding: 0 16px;
        background: #fff;
        color: #000;
        border: none;
        border-radius: 8px;
        font-size: 14px;
        cursor: pointer;
    }

    .search-btn:active {
        transform: scale(0.96);
    }

    /* ---------- Results ---------- */

    .search-results {
        padding: 16px 18px;
        overflow-y: auto;
        height: calc(100vh - 72px);
    }

    /* Empty / loading text */
    .search-results p { opacity:.6; font-size:14px; }
    /* Unified search page: native Scorika rows and Hamrahang-style media cards. */
    .content.scorika-search-page{position:fixed;inset:0;display:block;box-sizing:border-box;width:100%;height:100%;overflow-y:auto;padding:18px 16px 90px;align-items:initial;justify-content:initial}
    .content.scorika-search-page .search-header{position:sticky;top:0;z-index:20;display:flex;flex-wrap:wrap;align-content:flex-start;background:#000;padding:8px 0 14px}
    .scorika-search-page .search-input{min-width:0}
    .scorika-search-page .search-header>.page-header,.scorika-search-page .search-header>.scorika-search-tabs{width:100%;flex:0 0 100%}
    .scorika-search-tabs{display:flex;gap:8px;overflow-x:auto;padding:12px 0;white-space:nowrap;scrollbar-width:none}
    .scorika-search-tabs .item{flex:0 0 auto;padding:8px 15px;border-radius:20px;color:rgba(255,255,255,.72);background:#171717;font-size:14px}
    .scorika-search-tabs .item.active{color:#fff;background:#800000}
    .scorika-search-page .page-header{margin:12px 0}
    .search-result-section{margin-top:22px}
    .search-result-section>.section-header{display:flex;align-items:center;justify-content:space-between;gap:12px;margin:0 0 10px}
    .search-result-section>.section-header .title{margin:0;font-size:17px}
    .search-result-section>.section-header a{color:rgba(255,255,255,.65);font-size:13px}
    .search-book-strip,.search-author-strip{display:flex;gap:12px;overflow-x:auto;padding:2px 2px 12px;scrollbar-width:none}
    .search-author-strip.search-author-grid{display:grid;grid-template-columns:repeat(auto-fill,minmax(100px,1fr));gap:18px 12px;overflow:visible}
    .search-author-grid .search-author-card{width:100%;min-width:0;flex:auto}
    .search-author-grid .search-author-thumb{width:88px;height:88px;max-width:100%}
    .search-book-card{display:block;flex:0 0 176px;min-width:0;color:#fff}
    .search-book-thumb{width:100%;aspect-ratio:2/3;overflow:hidden;border-radius:9px;background:#171717}
    .search-book-thumb img{width:100%;height:100%;object-fit:cover}
    .search-book-title{margin-top:6px;overflow:hidden;white-space:nowrap;text-overflow:ellipsis;font-size:14px}
    .search-author-card{display:flex;flex:0 0 84px;width:84px;flex-direction:column;align-items:center;color:#fff;text-align:center}
    .search-author-thumb{width:64px;height:64px;overflow:hidden;border-radius:50%;background:#202020;box-shadow:0 2px 10px rgba(0,0,0,.35)}
    .search-author-thumb img{display:block;width:100%;height:100%;object-fit:cover;border-radius:50%}
    .search-author-name{width:100%;margin-top:7px;overflow:hidden;white-space:nowrap;text-overflow:ellipsis;font-size:13px}

    .song-relations{display:flex;flex-direction:column;gap:12px;width:100%;margin:12px 0 18px}
    .song-relation-group{display:flex;flex-direction:column;gap:6px}
    .song-relation-title{font-size:12px;font-weight:700;opacity:.72}
    .song-relation-items{display:flex;flex-wrap:wrap;gap:7px}
    .song-relation-link{display:inline-flex;align-items:center;max-width:100%;padding:6px 10px;border:1px solid rgba(255,255,255,.14);border-radius:16px;color:inherit;text-decoration:none;background:rgba(255,255,255,.045);font-size:12px;line-height:1.5}
    .song-relation-link:hover{background:rgba(255,255,255,.1);border-color:rgba(255,255,255,.3)}

    .search-no-results{padding:24px 8px;color:rgba(255,255,255,.65);text-align:center}
    @media(max-width:520px){.scorika-search-page{padding:8px 10px 80px}.scorika-search-page .search-header{gap:7px}.scorika-search-page .search-btn{padding:0 11px}.search-book-card{flex-basis:150px}}


    .p-top-6{
        padding-top: 6em;
    }

    .main-container {
        padding: 0;
        margin: 0;
        box-sizing: border-box;
    }

    .content{
        position: absolute;
        position: fixed;
        display: block;
        box-sizing: border-box;
        min-height: 0;
        align-items: center;
        justify-content: center;
        width: 100%;
        height: 100%;
        padding: 5em 0em 0em 0em;
        display: flex;
    }

    .left-box,
    .right-box,.left-menu {
        display: inline-block;
        vertical-align: top;
        height: 100%;
    }
    .left-menu {
        text-align: center;
        width: 7%;
        min-width: 42px;
    }

    #MenuBtn, #fsBtn{
        display: none;
    }

    /* css3 */
    .left-menu {
        display: flex;
        flex-direction: column;
        flex-shrink: 0;
        text-align: center;
        align-items: center;
    }

    .arrow-btn{
        width: 38px;
        height: 38px;
        background: transparent;
        border: 2px solid rgba(255, 255, 255, 0.2);
        border-radius: 25%;
        color: #fff;
        font-size: 18px;
        line-height: 1;
        margin-bottom: 5px;
        cursor: pointer;
		justify-items: center;
		place-items: center;
    }
	
	.arrow-btn svg{
		width: 24px;
		height: 24px;
	}

    .btn-active {
        border: 2px solid rgba(255, 255, 255, 0.2);
        border-radius: 25%;
        border-color: darkred;
    }

    .left-box {
        position: relative;
        width: 60%;
        vertical-align: top;
        box-sizing: border-box;
        padding-right:7px;

    }
    .sreach-container {
        display: block;
    }

    .sreach-container .search-input{
        display: inline-block;
        width: 100%;
        height: 60px;
        margin-bottom: 10px;
        background-color: hsla(0, 0%, 100%, .05);
        background: #111;
        border: 1px solid rgba(255, 255, 255, 0.15);
        border-radius: 10px;
        color: #fff;
        padding: 0 12px;
        font-size: 16px;
        outline: 0;
        outline: none;
        transition: all .3s ease;
    }
    .item-container {
        height: calc(100% - 70px); /* ارتفاع سرچ */
        overflow-y: auto;
        scroll-behavior: smooth;
        scrollbar-width: none;
    }

    .item-container {
        position: absolute;
        top: 70px;      
        bottom: 0;
        left: 0;
        right: 10px;
        overflow-y: auto;
    }
    .list-item{
        display: inline-block;
        width: 100%;
        height: 60px;
        margin-bottom:10px;
        background-color: hsla(0, 0%, 100%, .05);
        border-radius: 10px;
        outline: 0;
        transition: all .3s ease;
    }

    .left-box .item-inner:last-child {
        margin-bottom: 0;
    }

    .list-item .title{
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
        
    }
    .item-inner {
        padding: 8px 10px;
    }

    .item-inner .title1{
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
        font-size: 16px;
        line-height: 22px;
    }
    .item-inner .title2{
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
        font-size: 13px;
        line-height: 18px;
        opacity: 0.75;
        
    }
    .list-inner {
        display: flex;
        padding: 8px 10px;
        flex-direction: row;
        align-items: center;
    }

    .book-item{
        height: auto;
        
    }
    .artwork{
        display: inline-block;
        width: 120px;
        height: 170px;
    }
    .texts{
        padding-left: 10px;
    }

    .right-box {
        width: 40%;
        position: relative;
        text-align: center;
        z-index: -1;
    }


    .right-inner .thumb-book, .right-inner .thumb-author{
        position: relative;
        background: #000;
        overflow: hidden;
        box-shadow: 0 6px 14px rgba #0000008c (0, 0, 0, 0.55), 0 0 0 1px rgba(255, 255, 255, 0.04);
    }
    .right-inner .thumb-book{
        border-radius: 10px;
    }
    .right-inner .thumb-author{
        border-radius: 50%;
    }

    .right-inner .thumb-book:before, .right-inner .thumb-author:before {
        content: "";
        position: absolute;
        top: 0;
        left: 0;
        right: 0;
        height: 40%;
        background: linear-gradient(to bottom, rgba(255, 255, 255, 0.06), rgba(255, 255, 255, 0));
        pointer-events: none;
    }

    .right-inner img {
        max-width: 100%;
        height: auto;
        display: block;
        margin: 0 auto;
    }

    .right-inner .desc {
        margin-top: 10px;
        font-size: 14px;
    }



    /* Score title and favorite control: desktop layout */
    .score-container{
        display: grid;
        grid-template-columns: minmax(0, 1fr) auto;
        grid-template-areas: "title favorite";
        align-items: center;
        column-gap: 16px;
    }
    .score-container > .title{
        grid-area: title;
        display: flex;
        flex-direction: column;
        min-width: 0;
        width: auto;
        height: auto;
    }
    .score-container > .hm-favorite-button{
        grid-area: favorite;
        justify-self: end;
        margin: 0;
        flex: 0 0 auto;
    }
    .score-container .title .text1{
        margin-top: 7px;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
        font-size: 30px;
        line-height: 22px;
    }
    .score-container .title .text2{
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
        font-size: 16px;
        line-height: 22px;
    }

    /* ======== استایل پایه ======== */
	
	.page-detail-header-container {
		justify-items: center;
	}
	
	.page-detail-header-container .detail-content {
		grid-area: headings;
		display: flex;
		flex-direction: column;
		justify-content: flex-end;
		align-self: end;
		min-width: 0;
		width: 100%;
		margin-top: 10px;
		align-items: center;
	}
	
	.page-detail-header-container .thumbail {
		position: relative;
		grid-area: artwork;
		width: 50%;
		border-radius: 10px;
		box-shadow: 0 .5rem 1rem rgba(0, 0, 0, .3);
	}

    #progressContainer { width:100%; height:30px; background:#eee; position:relative; cursor:pointer; overflow:hidden; }
    #progressPlayed { position:absolute; top:0; left:0; z-index:1; width:0%; height:100%; background:#76c7c0; }
    #progressLoop { z-index:2; }
    #barMarkers { position:absolute; top:0; left:0; z-index:3; width:100%; height:100%; pointer-events:none; }
    #progressTimer{
        display: inline-block;
        color: #000;
        position: absolute;
        top: 0;
        right: 0;
        z-index: 4;
        padding-right: 10px;
        align-items: center;
        height: 100%;
        align-content: center;
        place-content: center;
        pointer-events: none;
    }

    #PrsloopBtn{
        display: none;
        height: 100%;
        background: transparent;
        border: none;
        color: #fff;
        font-size: 26px;
        line-height: 1;
        padding: 0;
        margin: 0;
        cursor: pointer;
    }

    @keyframes blinkLoop {
        0%   { opacity: 1; }
        50%  { opacity: 0.25; }
        100% { opacity: 1; }
    }

    .loopBtn.blink-active span{
        animation: blinkLoop 0.8s infinite;
    }

    .barToggleBtn.blink-active span{
        animation: blinkLoop 0.8s infinite;
    }


    .instrumentBtn { margin:16px; }

    .progress-info{
        display: flex;           /* همه آیتم‌ها پشت سر هم */
        align-items: center;     /* وسط چین عمودی */
        gap: 16px;               /* فاصله بین آیتم‌ها */
        font-family: Arial, sans-serif;
        font-size: 14px;
        padding: 10px 0px;
    }

    #progressLoop {
        width: 0%;
        height: 100%;
        background: rgba(76, 175, 80, 0.5); /* سبز نیمه شفاف */
        position: absolute;
        top: 0;
        left: 0;
        pointer-events: none;
    }

    .tempo-display span {
    cursor: pointer;
    font-weight: bold;
    }
    .tempo-input {
    width: 60px;
    font-size: 14px;
    border: none;
        outline: none;
        box-shadow: none;
        text-align: center;
        border-radius: 4px;
        width: 5ch;       
        max-width: 5ch;

    }
    .tempo-input:focus {
        outline: none;
        box-shadow: none;
    }
    /* Chrome, Edge, Safari */
    .tempo-input::-webkit-inner-spin-button,
    .tempo-input::-webkit-outer-spin-button {
        -webkit-appearance: none;
        margin: 0;
    }

    /* Firefox */
    .tempo-input {
        -moz-appearance: textfield;
    }




    /* ===== Track Row ===== */
    .track-row{
        display:flex;
        height:28px;
        border-bottom:1px solid #333;
    }

    /* ===== Left Info ===== */
    .track-info{
        display:flex;
        align-items:center;
        width:280px;
        background:#1b1b1b;
        border-right:1px solid #333;
        padding:0 6px;
    }

    .track-num{color: #bbb;    width:20px;    text-align:center;    font-weight:bold;}
    .track-name{color: #bbb;    width:60px;    font-size:13px;    padding-left:6px;}
    .track-btns{    width:60px;    text-align:center;}
    .btn{    width:26px;    height:22px;    margin:0 2px;    font-size:12px;    cursor:pointer;}
    .track-inst{    flex:1;    font-size:12px;    color:#bbb;    padding-left:6px;}



    /* ===== Beat Marker ===== */
    .bar{
        width:32px;            /* عرض هر بیت */
        
    }
    .bar_row_1{background:yellow;}
    .bar_row_2{background:blue;}
    .bar_row_3{background:green;}
    .bar_row_4{background:orange;}


    .track-info:last-child{border:none}

    .barActive{
        background:red;
    }



    .track-bar {
    display: flex;
    width: 100%;
    border: 1px solid #333;
    background:#111;
    color:#bbb;
        margin-bottom: 10px;
    }

    /* ستون info سمت چپ */
    .track-info-column {
    display: flex;
    flex-direction: column;
    }

    .track-info {
    height:28px;
    border-bottom:1px solid #333;
    }

    /* ===== Timeline ===== */
    .track-timeline{
        background:#151515;
        display:block;
        width:max-content;
    }

    .beats{
        display:flex;
        flex-wrap:nowrap;
        height:28px;
        min-width:max-content;
    }

    /* Every staff gets an aligned row over the same playback bar map. */
    .track-timeline-column {
        flex:1;
        min-width:0;
        white-space:nowrap;
        overflow-x:auto;
        overflow-y:hidden;
    }

    .track-timeline-row {
        display:block;
        height:28px;
        min-width:max-content;
        text-align:left;
        border-bottom:1px solid #333;
    }

    .bar {
        position:relative;
        box-sizing:border-box;
        flex:0 0 28px;
        width:26px;
        height:26px;
        margin:1px;
        cursor:pointer;
    }

    .bar-measure-number {
        position:absolute;
        top:50%;
        left:50%;
        min-width:18px;
        padding:0 2px;
        border-radius:3px;
        background:rgba(0,0,0,.72);
        color:#fff;
        font-size:10px;
        font-weight:bold;
        line-height:16px;
        text-align:center;
        transform:translate(-50%,-50%);
        pointer-events:none;
    }

    .btn.solo-on {
        background: #2d8cff;
        color: #fff;
    }

    .btn.mute-on {
        background: #e74c3c;
        color: #fff;
    }

    .staff {
        max-height: 400px;
        max-width: 100%;
        min-width: 0;
        overflow-x: auto;
        overflow-y: auto;
        -webkit-overflow-scrolling: touch;
        overscroll-behavior: contain;
        touch-action: pan-x pan-y;
    }
    .collapsible {
        transition: height 0.3s ease;
    }
    .home-menu{
        display: none;
    }
    .s-piano {
        padding: 0 ;
        position: fixed;
    }
    .rigth-content {
        display: flex;
        position: relative;
        width: 100%;
        height: 100%;
        min-width: 100px;
        align-content: center;
        align-items: flex-start;
        flex-direction: row;
    }

    .rigth-content .right-box:empty {
        display: none;
    }

    .rigth-content .top-logo {
        
        display: none;
        top: 0.5em;
        left: 1em;
        width: 120px;
        text-align: center;
        padding: 0px;
        align-items: center;
    }

    /* ===== BASE TOAST LAYER ===== */
    .toast-layer {
        position: absolute;
        bottom: 0;
        left: 0;
        width: 100%;
        height: 0;
        background-color: #070707;
        overflow: hidden;
        z-index: 100;
        transition: height 0.3s ease;
        display: flex;
        justify-content: center;
    }

    .toast-content {
        display: flex;
        flex-direction: column;
        gap: 8px;
        padding: 12px;
    }

    .toast-layer.show {
        height: 100%;
    }

    .toast-close {
        position: absolute;
        top: 12px;
        right: 12px;
        z-index: 5;
    }
    .toast-layer h5{
        text-align: center;
        padding: 12px;
        font-size: 1em;
    }



    #log-container {
        position: fixed;
        bottom: 10px;
        left: 50%;
        transform: translateX(-50%);
        z-index: 9999;
        display: flex;
        flex-direction: column;
        gap: 6px;
        pointer-events: none;
    }

    .hmapi-log {
        min-width: 220px;
        max-width: 90vw;
        background: rgba(30,30,30,0.95);
        color: #fff;
        padding: 10px 14px;
        border-radius: 8px;
        font-size: 13px;
        box-shadow: 0 6px 20px rgba(0,0,0,0.4);

        opacity: 0;
        transform: translateY(20px);
        animation: hmapi-in 0.35s ease forwards,
                hmapi-out 0.35s ease forwards 2.65s;
    }

    .hmapi-log.error { background: rgba(120,20,20,0.95); }
    .hmapi-log.warn  { background: rgba(120,90,20,0.95); }
    .hmapi-log.info  { background: rgba(20,120,20,0.95); }

    @keyframes hmapi-in {
        to {
            opacity: 1;
            transform: translateY(0);
        }
    }

    @keyframes hmapi-out {
        to {
            opacity: 0;
            transform: translateY(20px);
        }
    }

    #TrackBarShow{
        display: none;
    }
    .score-layer {
        position: relative;
        display: flex;
        flex-direction: column;
        flex: 1;
    }

    .staff,
    .track-bar {
        position: relative;
        flex: 1;
    }
    /* ===== SCORE (STAFF / TRACKS) ===== */
    .score-layer {
        position: relative;
        flex: 1;
    }

    /* TRACKS جایگزین STAFF */
    .track-bar {
        background: rgba(20, 20, 20, 0.95);
    }

    .show-tracks .track-bar {
        display: block;
    }

    .show-tracks .staff {
        display: none;
    }

    /* ===== PIANO ===== */


    .hide-piano #PianoLayer {
        display: none;
    }

    .show-staff .staff { display: block; }
    .hide-staff .staff { display: none; }

    .show-piano #PianoLayer { display: block;flex: 1; }
    .hide-piano #PianoLayer { display: none; }

    .show-tracks .track-bar { display: flex; }
    .hide-tracks .track-bar { display: none; }

    .show-tracks .editor-content {
        visibility: hidden;
    }

    .top-bar, .content-phone{display: none;}
    #nav-menu {display: none;}

    /* Scorika mobile navigation — visibility is centralized in main.css. */
    .navbar-m .menu {
        display: flex;
        flex-direction: row;
        align-items: stretch;
        justify-content: space-around;
        width: 100%;
        padding: 5px 3px;
        margin: 0;
        background: #070707;
        border-top: 1px solid #a73537;
        box-shadow: 0 0 4px 4px rgba(0, 0, 0, .7);
    }
    .navbar-m .item {
        display: flex;
        flex: 1 1 0;
        min-width: 0;
        min-height: 52px;
        flex-direction: column;
        align-items: center;
        justify-content: center;
        color: #777;
        font-size: 10px;
        line-height: 1.2;
        text-align: center;
        text-decoration: none;
        -webkit-tap-highlight-color: transparent;
    }
    .navbar-m .item > span:first-child {
        display: flex;
        width: 25px;
        height: 25px;
        align-items: center;
        justify-content: center;
        margin-bottom: 4px;
    }
    .navbar-m .item svg {
        display: block;
        width: 100%;
        height: 100%;
        fill: currentColor;
    }
    .navbar-m .item .label {
        display: block;
        max-width: 100%;
        white-space: nowrap;
    }
    .navbar-m .item.active { color: #fff; }

    @media (max-width: 768px) {

    }

    /* ================== MOBILE LOGIC ================== */
    @media (min-width: 768px) {
        

    }

    /* موبایل عمودی */
    @media screen
    and (orientation: portrait)
    and (max-width: 767px)
    and (pointer: coarse) {
        /*.content{display: none;}*/
        .header-logo, .left-menu, .desk-home{display: none;}
        .top-bar, .phone-home{display: block;}
        .navbar-m {
            position: fixed;
            left: 0;
            right: 0;
            bottom: 0;
            z-index: 30;
            pointer-events: auto;
        }
        .app-bar .app-bar-nav {
            border-width: 1px 0 0;
            border-top: 1px solid #a73537;
            box-shadow: 0 0 4px 4px #1c1f2433;
            -webkit-box-shadow: 0 0 4px 4px rgba(0, 0, 0, .7);
            box-shadow: 0 0 4px 4px rgba(0, 0, 0, .7);
            justify-content: space-between;
            padding: 4px;
        }
        
        #FSBtn, #nav-account{
            display: none;
        }
        #nav-menu{display: inline-block;}
        
        .top-bar-content .header-logo {
            position: relative;
            display: inline-block;
            width: 90px;
            max-height: 32px;
            text-align: center;
            padding: 0px;
            top: auto;
            left: auto;
            right: auto;
        }
		
		.page-detail-header-container{
			width: 100%;
		}
        
        .instrumentBtn {
            margin: 0px;
        }
        
        .content{
            overflow: auto;
            padding: 40px 6px 70px 6px;
        }
        
        .rigth-content{
            flex-direction: column;
        }
        
        .left-box{
            order:2;
            width: 100%;
            height: fit-content;
            margin: 0;
        }
            
        .right-box{
            order:1;
            flex-direction: row;
            align-items: center;
            align-content: center;
            padding: 5px 0;
        }
        
        .item-container {
            position: relative;
            height: auto;    
            top: auto;
            bottom: auto;
            left: auto;
            right: auto;
        }
        
        .right-inner {
            flex: 1;
        }
        
        .sreach-container {
            position: sticky;
            top: 0px;
            padding-top: 5px;
            z-index: 10;
            background: #000; /* خیلی مهم که زیرش معلوم نشه */
        }

        .rotate-warning {
            display: flex;
        }
    }

    /* موبایل افقی */
    @media screen
    and (orientation: landscape)
    and (max-width: 900px)
    and (pointer: coarse) {
        .top-bar, .content-phone{display: none;}
        #TrackBarBtn{
            display: none;
        }
        #TrackBarShow{
            display: block;
        }
        .score-layer {
            position: relative;
            display: block;
        }

        .staff,
        .track-bar {
            position: absolute;
        }

        .track-bar {
            background: rgba(20, 20, 20, 0.95);
            display: none;
        }

        .show-tracks .track-bar {
            display: flex;
        }

        .show-tracks .staff {
            display: none;
        }
        
        
        .header-logo {
            display: none;
        }
        
        .rigth-content{
            display: flex;
            flex-direction: column;
            flex: 1;
            padding-left: 7px;
            padding-top: 10px;
            flex-direction: row;
            align-items: flex-start;
        }
        
        .rigth-content .left-box{
            width: 100%;
            display: flex;
            flex-direction: column;
            flex: 1;
        }
        
        .track-bar{
            display: none;
        }
        
        .section-carousel-container{
            margin:0;
        }
        .home-menu{
            display: flex;
        }
        .left-menu {
            justify-content: space-around;
        }
        .arrow-btn {
            margin:0;
        }
        .content {
            display: flex;
            padding: 0;
        }
        
        .left-top {
            justify-content: flex-start;
        }
        .ls-container{
            display: flex;
            flex-direction: row;
            align-items: center;
            flex-wrap: nowrap;
            gap: 10px;
        }
        .list-inner {
            flex-direction: column;
        }
        .book-item{
            max-width: 140px;
        }  
        .texts{
            position: relative;
            padding: 0;
            width: 100%;
            width: -webkit-fill-available;
        }
        #MenuBtn, #fsBtn {
            display: block;
        }
        
        .play-btn {
            order: 999;
            margin-top: auto;
            margin-bottom: 0px;
        }
        
        #StaffBtn, #loopBtn, #InstrumentBtn, #sustainBtn, #barToggleBtn{
            display: none;
        }
        
        /* ===== TITLE BAR: text - favorite - text ===== */
        .score-container {
            display: grid;
            grid-template-columns: minmax(0, 1fr) auto minmax(0, 1fr);
            grid-template-areas: "text1 favorite text2";
            align-items: center;
            column-gap: 10px;
            padding-bottom: 6px;
        }
        .score-container > .title {
            display: contents;
        }
        .score-container .title .text1 {
            grid-area: text1;
            min-width: 0;
            overflow: hidden;
            text-overflow: ellipsis;
            white-space: nowrap;
            font-size: large;
            direction: ltr;
            text-align: left;
        }
        .score-container .title .text2 {
            grid-area: text2;
            display: block;
            min-width: 0;
            overflow: hidden;
            text-overflow: ellipsis;
            white-space: nowrap;
            font-size: large;
            direction: rtl;
            text-align: right;
        }
        .score-container > .hm-favorite-button {
            grid-area: favorite;
            justify-self: center;
            margin: 0;
            white-space: nowrap;
        }
        .progress-layer{    
            display: flex;
        }
        
        .progress-info{
            display: flex;
            align-items: center;
            justify-content: center;
            gap: 8px;
            white-space: nowrap;
            flex-shrink: 0;
            color: #fff;
            padding: 0 0 0 8px;
        }
        
        #PrsloopBtn {
            display:block;
        }
        .tempo-display label{
            display: none;
        }
        
        .barbeat-display label{
            display: none;
        }
        
        #progressContainer{
            flex: 1;
        }
        
        .b-piano{
			padding: 0;
			padding-right: 7px;
            bottom: 34px;
        }
        
        .s-piano{
            position: absolute;
            bottom: 34px;
            padding: 0;

        }
        
        #show_note{
            display: none;
        }
        
        .rotate-warning {
            display: none;
        }
    }

    .slider-oct {
        margin-top: 20px;
        align-items: center;
        color: #fff;
        width: 100%;
    }

    .slider-oct input[type=range] {
        -webkit-appearance: none;
        width: 100%;
        height: 7px;
        background: #003090;
        border-radius: 2px;
        outline: none;
    }

    .slider-oct input[type=range]::-webkit-slider-thumb {
        -webkit-appearance: none;
        width: 16px;
        height: 16px;
        border-radius: 50%;
        background: #ff9000;
        cursor: pointer;
    }

</style>
</head>
<body>
<script>
//document.body.style.margin = "0";
//document.body.style.padding = "0";
/* SVG capability — progressive enhancement for modern browsers */
window.HA_SVG = (function () {
    try {
        return !!(document.createElementNS &&
            document.createElementNS("http://www.w3.org/2000/svg", "svg").createSVGRect);
    } catch (e) {
        return false;
    }
})();
</script>
<div id="app-splash">
    <img src="/image/scorika_logo.svg" alt="Scorika">
</div>
<div class="ln">
    <div class="ln-app">
    <nav class="top-bar" aria-label="Mobile top bar">
        <div class="top-bar-content">
            <button class="top-bar-action" id="topBarBack" type="button" aria-label="Back" title="Back"></button>
            <div class="top-bar-brand"><img src="/image/hamrah_music_logo.svg" title="Scorika" alt="همراه موزیک" height="32"></div>
            <button class="top-bar-action" id="topBarSettings" type="button" aria-label="Settings" aria-expanded="false" aria-controls="topBarSettingsPanel" title="Settings"></button>
        </div>
    </nav>
    <div class="top-bar-settings-backdrop" id="topBarSettingsPanel" hidden>
        <section class="top-bar-settings-sheet" role="dialog" aria-modal="true" aria-label="Settings">
            <header class="top-bar-settings-header">
                <div class="top-bar-settings-title">Settings</div>
            </header>
            <div class="top-bar-settings-content"></div>
            <div class="top-bar-settings-footer" id="topBarSettingsFooter"></div>
        </section>
    </div>
        
        <div id="main" class="main-container">
        </div>
        <div class="header-logo">
            <div><img class="logo" src="/image/hamrah_music_logo.svg"></img></div>
        </div>        
        <div class="app-bar"><!-- CRAB --></div>
        <div class="navbar-m"><!-- CRNB --></div>
        <div id="log-container"></div>
        <div class="vis-none">
            <div id="Piano">
                <div class="piano-octave" data-octave="0">
                    <div class="piano-key">
                    <div class="piano-key__white" data-key="21" data-note="A0" data-color="A"></div>
                    <div class="piano-key__black" data-key="22" data-note="Bb0" data-color="Bb"></div>
                </div>
                    <div class="piano-key">
                    <div class="piano-key__white" data-key="23" data-note="B0" data-color="B"></div>
                </div>
                </div>
                <div class="piano-octave" data-octave="1">
                    <div class="piano-key">
                    <div class="piano-key__white" data-key="24" data-note="C1" data-color="C"></div>
                    <div class="piano-key__black" data-key="25" data-note="Db1" data-color="Db"></div>
                </div>
                    <div class="piano-key">
                    <div class="piano-key__white" data-key="26" data-note="D1" data-color="D"></div>
                    <div class="piano-key__black" data-key="27" data-note="Eb1" data-color="Eb"></div>
                </div>
                    <div class="piano-key">
                    <div class="piano-key__white" data-key="28" data-note="E1" data-color="E"></div>
                </div>
                    <div class="piano-key">
                    <div class="piano-key__white" data-key="29" data-note="F1" data-color="F"></div>
                    <div class="piano-key__black" data-key="30" data-note="Gb1" data-color="Gb"></div>
                </div>
                    <div class="piano-key">
                    <div class="piano-key__white" data-key="31" data-note="G1" data-color="G"></div>
                    <div class="piano-key__black" data-key="32" data-note="Ab1" data-color="Ab"></div>
                </div>
                    <div class="piano-key">
                    <div class="piano-key__white" data-key="33" data-note="A1" data-color="A"></div>
                    <div class="piano-key__black" data-key="34" data-note="Bb1" data-color="Bb"></div>
                </div>
                    <div class="piano-key">
                    <div class="piano-key__white" data-key="35" data-note="B1" data-color="B"></div>
                </div>
                </div>
                <div class="piano-octave" data-octave="2">
                    <div class="piano-key">
                    <div class="piano-key__white" data-key="36" data-note="C2" data-color="C"></div>
                    <div class="piano-key__black" data-key="37" data-note="Db2" data-color="Db"></div>
                </div>
                    <div class="piano-key">
                    <div class="piano-key__white" data-key="38" data-note="D2" data-color="D"></div>
                    <div class="piano-key__black" data-key="39" data-note="Eb2" data-color="Eb"></div>
                </div>
                    <div class="piano-key">
                    <div class="piano-key__white" data-key="40" data-note="E2" data-color="E"></div>
                </div>
                    <div class="piano-key">
                    <div class="piano-key__white" data-key="41" data-note="F2" data-color="F"></div>
                    <div class="piano-key__black" data-key="42" data-note="Gb2" data-color="Gb"></div>
                </div>
                    <div class="piano-key">
                    <div class="piano-key__white" data-key="43" data-note="G2" data-color="G"></div>
                    <div class="piano-key__black" data-key="44" data-note="Ab2" data-color="Ab"></div>
                </div>
                    <div class="piano-key">
                    <div class="piano-key__white" data-key="45" data-note="A2" data-color="A"></div>
                    <div class="piano-key__black" data-key="46" data-note="Bb2" data-color="Bb"></div>
                </div>
                    <div class="piano-key">
                    <div class="piano-key__white" data-key="47" data-note="B2" data-color="B"></div>
                </div>
                </div>
                <div class="piano-octave" data-octave="3">
                    <div class="piano-key">
                    <div class="piano-key__white" data-key="48" data-note="C3" data-color="C"></div>
                    <div class="piano-key__black" data-key="49" data-note="Db3" data-color="Db"></div>
                </div>
                    <div class="piano-key">
                    <div class="piano-key__white" data-key="50" data-note="D3" data-color="D"></div>
                    <div class="piano-key__black" data-key="51" data-note="Eb3" data-color="Eb"></div>
                </div>
                    <div class="piano-key">
                    <div class="piano-key__white" data-key="52" data-note="E3" data-color="E"></div>
                </div>
                    <div class="piano-key">
                    <div class="piano-key__white" data-key="53" data-note="F3" data-color="F"></div>
                    <div class="piano-key__black" data-key="54" data-note="Gb3" data-color="Gb"></div>
                </div>
                    <div class="piano-key">
                    <div class="piano-key__white" data-key="55" data-note="G3" data-color="G"></div>
                    <div class="piano-key__black" data-key="56" data-note="Ab3" data-color="Ab"></div>
                </div>
                    <div class="piano-key">
                    <div class="piano-key__white" data-key="57" data-note="A3" data-color="A"></div>
                    <div class="piano-key__black" data-key="58" data-note="Bb3" data-color="Bb"></div>
                </div>
                    <div class="piano-key">
                    <div class="piano-key__white" data-key="59" data-note="B3" data-color="B"></div>
                </div>
                </div>
                <div class="piano-octave" data-octave="4">
                    <div class="piano-key">
                    <div class="piano-key__white" data-key="60" data-note="C4" data-color="C"></div>
                    <div class="piano-key__black" data-key="61" data-note="Db4" data-color="Db"></div>
                </div>
                    <div class="piano-key">
                    <div class="piano-key__white" data-key="62" data-note="D4" data-color="D"></div>
                    <div class="piano-key__black" data-key="63" data-note="Eb4" data-color="Eb"></div>
                </div>
                    <div class="piano-key">
                    <div class="piano-key__white" data-key="64" data-note="E4" data-color="E"></div>
                </div>
                    <div class="piano-key">
                    <div class="piano-key__white" data-key="65" data-note="F4" data-color="F"></div>
                    <div class="piano-key__black" data-key="66" data-note="Gb4" data-color="Gb"></div>
                </div>
                    <div class="piano-key">
                    <div class="piano-key__white" data-key="67" data-note="G4" data-color="G"></div>
                    <div class="piano-key__black" data-key="68" data-note="Ab4" data-color="Ab"></div>
                </div>
                    <div class="piano-key">
                    <div class="piano-key__white" data-key="69" data-note="A4" data-color="A"></div>
                    <div class="piano-key__black" data-key="70" data-note="Bb4" data-color="Bb"></div>
                </div>
                    <div class="piano-key">
                    <div class="piano-key__white" data-key="71" data-note="B4" data-color="B"></div>
                </div>
                </div>
                <div class="piano-octave" data-octave="5">
                    <div class="piano-key">
                    <div class="piano-key__white" data-key="72" data-note="C5" data-color="C"></div>
                    <div class="piano-key__black" data-key="73" data-note="Db5" data-color="Db"></div>
                </div>
                    <div class="piano-key">
                    <div class="piano-key__white" data-key="74" data-note="D5" data-color="D"></div>
                    <div class="piano-key__black" data-key="75" data-note="Eb5" data-color="Eb"></div>
                </div>
                    <div class="piano-key">
                    <div class="piano-key__white" data-key="76" data-note="E5" data-color="E"></div>
                </div>
                    <div class="piano-key">
                    <div class="piano-key__white" data-key="77" data-note="F5" data-color="F"></div>
                    <div class="piano-key__black" data-key="78" data-note="Gb5" data-color="Gb"></div>
                </div>
                    <div class="piano-key">
                    <div class="piano-key__white" data-key="79" data-note="G5" data-color="G"></div>
                    <div class="piano-key__black" data-key="80" data-note="Ab5" data-color="Ab"></div>
                </div>
                    <div class="piano-key">
                    <div class="piano-key__white" data-key="81" data-note="A5" data-color="A"></div>
                    <div class="piano-key__black" data-key="82" data-note="Bb5" data-color="Bb"></div>
                </div>
                    <div class="piano-key">
                    <div class="piano-key__white" data-key="83" data-note="B5" data-color="B"></div>
                </div>
                </div>
                <div class="piano-octave" data-octave="6">
                    <div class="piano-key">
                    <div class="piano-key__white" data-key="84" data-note="C6" data-color="C"></div>
                    <div class="piano-key__black" data-key="85" data-note="Db6" data-color="Db"></div>
                </div>
                    <div class="piano-key">
                    <div class="piano-key__white" data-key="86" data-note="D6" data-color="D"></div>
                    <div class="piano-key__black" data-key="87" data-note="Eb6" data-color="Eb"></div>
                </div>
                    <div class="piano-key">
                    <div class="piano-key__white" data-key="88" data-note="E6" data-color="E"></div>
                </div>
                    <div class="piano-key">
                    <div class="piano-key__white" data-key="89" data-note="F6" data-color="F"></div>
                    <div class="piano-key__black" data-key="90" data-note="Gb6" data-color="Gb"></div>
                </div>
                    <div class="piano-key">
                    <div class="piano-key__white" data-key="91" data-note="G6" data-color="G"></div>
                    <div class="piano-key__black" data-key="92" data-note="Ab6" data-color="Ab"></div>
                </div>
                    <div class="piano-key">
                    <div class="piano-key__white" data-key="93" data-note="A6" data-color="A"></div>
                    <div class="piano-key__black" data-key="94" data-note="Bb6" data-color="Bb"></div>
                </div>
                    <div class="piano-key">
                    <div class="piano-key__white" data-key="95" data-note="B6" data-color="B"></div>
                </div>
                </div>
                <div class="piano-octave" data-octave="7">
                    <div class="piano-key">
                    <div class="piano-key__white" data-key="96" data-note="C7" data-color="C"></div>
                    <div class="piano-key__black" data-key="97" data-note="Db7" data-color="Db"></div>
                </div>
                    <div class="piano-key">
                    <div class="piano-key__white" data-key="98" data-note="D7" data-color="D"></div>
                    <div class="piano-key__black" data-key="99" data-note="Eb7" data-color="Eb"></div>
                </div>
                    <div class="piano-key">
                    <div class="piano-key__white" data-key="100" data-note="E7" data-color="E"></div>
                </div>
                    <div class="piano-key">
                    <div class="piano-key__white" data-key="101" data-note="F7" data-color="F"></div>
                    <div class="piano-key__black" data-key="102" data-note="Gb7" data-color="Gb"></div>
                </div>
                    <div class="piano-key">
                    <div class="piano-key__white" data-key="103" data-note="G7" data-color="G"></div>
                    <div class="piano-key__black" data-key="104" data-note="Ab7" data-color="Ab"></div>
                </div>
                    <div class="piano-key">
                    <div class="piano-key__white" data-key="105" data-note="A7" data-color="A"></div>
                    <div class="piano-key__black" data-key="106" data-note="Bb7" data-color="Bb"></div>
                </div>
                    <div class="piano-key">
                    <div class="piano-key__white" data-key="107" data-note="B7" data-color="B"></div>
                </div>
                </div>
                <div class="piano-octave" data-octave="8">
                    <div class="piano-key">
                    <div class="piano-key__white" data-key="108" data-note="C8" data-color="C"></div>
                    <div class="piano-key__black" data-key="109" data-note="Db8" data-color="Db"></div>
                </div>
                </div>
            </div>
            <div id="Cpiano" class="relative flex items-center flex-col justify-center flex justify-center" style="flex:1 1 420px;" >
            <svg id="CPiano" class="w-song w-full min-w-full" version="1.1" baseProfile="full" viewBox="-50 -50 1100 1100" xmlns="http://www.w3.org/2000/svg" text-anchor="middle" dominant-baseline="middle" >
                <defs >
                    <filter id="shadow" >
                        <feDropShadow dx="0" dy="0" stdDeviation="8" flood-opacity="0.2" ></feDropShadow>
                    </filter>
                    <filter id="blur" x="-1" y="-1" width="300" height="300" >
                        <feGaussianBlur i="" n="SourceGraphic" stdDeviation="20" ></feGaussianBlur>
                    </filter>
                    <filter id="blur-less" x="-1" y="-1" width="300" height="300" >
                        <feGaussianBlur i="" n="SourceGraphic" stdDeviation="15" ></feGaussianBlur>
                    </filter>
                </defs>
                <g transform="translate(500, 500) " >
                    <!--[-->
                    <g class="keys" data-key="60" data-note="C4" data-color="C">
                        <g class="key cursor-pointer" >
                            <g class="petal" transform="rotate(0) translate(2,-120) " fill="#fff" opacity="1" style="transition:all 100ms ease-out;" filter="url(#shadow)" >
                                <path d="M 0,0 a 30,30,0,0,0,25,-20 l 70 -260 a 120,120,0,0,0,2,-20 a 100,100,0,0,0,-200,0 a 120,120,0,0,0,2,20 l 70,260 a 30,30,0,0,0,25,20z" ></path>
                            </g>
                            <g class="note select-none" transform="translate(2.5717582782094416e-14, -420)" >
                                <circle class="transition" style="transition:all 100ms ease-out;" fill="hsla(0,100%,45%,1)" r="85" ></circle>
                                <text class="transition" font-size="50" font-weight="bold" fill="white" >
                                    <tspan id="t0" dy="5" text-anchor="middle" dominant-baseline="middle" >C</tspan>
                                </text>
                            </g>
                        </g>
                    </g>
                    <g class="keys" data-key="61" data-note="Db4" data-color="Db">
                        <g class="key cursor-pointer" >
                            <g class="petal" transform="rotate(30) translate(2,-120) " fill="#333" opacity="1" style="transition:all 100ms ease-out;" filter="url(#shadow)" >
                                <path d="M 0,0 a 30,30,0,0,0,25,-20 l 70 -260 a 120,120,0,0,0,2,-20 a 100,100,0,0,0,-200,0 a 120,120,0,0,0,2,20 l 70,260 a 30,30,0,0,0,25,20z" ></path>
                            </g>
                            <g class="note select-none" transform="translate(210.00000000000006, -363.7306695894642)" >
                                <circle class="transition" style="transition:all 100ms ease-out;" fill="hsla(20,100%,40%,1)" r="85" ></circle>
                                <text class="transition" font-size="50" font-weight="bold" fill="white" >
                                    <tspan dy="5" text-anchor="middle" dominant-baseline="middle" >C#/Db</tspan>
                                </text>
                            </g>
                        </g>
                    </g>
                    <g class="keys" data-key="62" data-note="D4" data-color="D">
                        <g class="key cursor-pointer" >
                            <g class="petal" transform="rotate(60) translate(2,-120) " fill="#fff" opacity="1" style="transition:all 100ms ease-out;" filter="url(#shadow)" >
                                <path d="M 0,0 a 30,30,0,0,0,25,-20 l 70 -260 a 120,120,0,0,0,2,-20 a 100,100,0,0,0,-200,0 a 120,120,0,0,0,2,20 l 70,260 a 30,30,0,0,0,25,20z" ></path>
                            </g>
                            <g class="note select-none" transform="translate(363.73066958946424, -209.99999999999997)" >
                                <circle class="transition" style="transition:all 100ms ease-out;" fill="hsla(20,100%,50%,1)" r="85" ></circle>
                                <text class="transition" font-size="50" font-weight="bold" fill="white" >
                                    <tspan dy="5" text-anchor="middle" dominant-baseline="middle" >D</tspan>
                                </text>
                            </g>
                        </g>
                    </g>
                    <g class="keys" data-key="63" data-note="Eb4" data-color="Eb">
                        <g class="key cursor-pointer" >
                            <g class="petal" transform="rotate(90) translate(2,-120) " fill="#333" opacity="1" style="transition:all 100ms ease-out;" filter="url(#shadow)" >
                                <path d="M 0,0 a 30,30,0,0,0,25,-20 l 70 -260 a 120,120,0,0,0,2,-20 a 100,100,0,0,0,-200,0 a 120,120,0,0,0,2,20 l 70,260 a 30,30,0,0,0,25,20z" ></path>
                            </g>
                            <g class="note select-none" transform="translate(420, 0)" >
                                <circle class="transition" style="transition:all 100ms ease-out;" fill="hsla(50,100%,40%,1)" r="85" ></circle>
                                <text class="transition" font-size="50" font-weight="bold" fill="white" >
                                    <tspan dy="5" text-anchor="middle" dominant-baseline="middle" >D#/Eb</tspan>
                                </text>
                            </g>
                        </g>
                    </g>
                    <g class="keys" data-key="64" data-note="E4" data-color="E">
                        <g class="key cursor-pointer" >
                            <g class="petal" transform="rotate(120) translate(2,-120) " fill="#fff" opacity="1" style="transition:all 100ms ease-out;" filter="url(#shadow)" >
                                <path d="M 0,0 a 30,30,0,0,0,25,-20 l 70 -260 a 120,120,0,0,0,2,-20 a 100,100,0,0,0,-200,0 a 120,120,0,0,0,2,20 l 70,260 a 30,30,0,0,0,25,20z" ></path>
                            </g>
                            <g class="note select-none" transform="translate(363.73066958946424, 209.99999999999997)" >
                                <circle class="transition" style="transition:all 100ms ease-out;" fill="hsla(50,100%,50%,1)" r="85" ></circle>
                                <text class="transition" font-size="50" font-weight="bold" fill="white" >
                                    <tspan dy="5" text-anchor="middle" dominant-baseline="middle" >E</tspan>
                                </text>
                            </g>
                        </g>
                    </g>
                    <g class="keys" data-key="65" data-note="F4" data-color="F">
                        <g class="key cursor-pointer" >
                            <g class="petal" transform="rotate(150) translate(2,-120) " fill="#fff" opacity="1" style="transition:all 100ms ease-out;" filter="url(#shadow)" >
                                <path d="M 0,0 a 30,30,0,0,0,25,-20 l 70 -260 a 120,120,0,0,0,2,-20 a 100,100,0,0,0,-200,0 a 120,120,0,0,0,2,20 l 70,260 a 30,30,0,0,0,25,20z" ></path>
                            </g>
                            <g class="note select-none" transform="translate(210.00000000000006, 363.7306695894642)" >
                                <circle class="transition" style="transition:all 100ms ease-out;" fill="hsla(90,100%,40%,1)" r="85" ></circle>
                                <text class="transition" font-size="50" font-weight="bold" fill="white" >
                                    <tspan dy="5" text-anchor="middle" dominant-baseline="middle" >F</tspan>
                                </text>
                            </g>
                        </g>
                    </g>
                    <g class="keys" data-key="66" data-note="Gb4" data-color="Gb">
                        <g class="key cursor-pointer" >
                            <g class="petal" transform="rotate(180) translate(2,-120) " fill="#333" opacity="1" style="transition:all 100ms ease-out;" filter="url(#shadow)" >
                                <path d="M 0,0 a 30,30,0,0,0,25,-20 l 70 -260 a 120,120,0,0,0,2,-20 a 100,100,0,0,0,-200,0 a 120,120,0,0,0,2,20 l 70,260 a 30,30,0,0,0,25,20z" ></path>
                            </g>
                            <g class="note select-none" transform="translate(2.5717582782094416e-14, 420)" >
                                <circle class="transition" style="transition:all 100ms ease-out;" fill="hsla(145,100%,30%,1)" r="85" ></circle>
                                <text class="transition" font-size="50" font-weight="bold" fill="white" >
                                    <tspan dy="5" text-anchor="middle" dominant-baseline="middle" >F#/Gb</tspan>
                                </text>
                            </g>
                        </g>
                    </g>
                    <g class="keys" data-key="67" data-note="G4" data-color="G">
                        <g class="key cursor-pointer" >
                            <g class="petal" transform="rotate(210) translate(2,-120) " fill="#fff" opacity="1" style="transition:all 100ms ease-out;" filter="url(#shadow)" >
                                <path d="M 0,0 a 30,30,0,0,0,25,-20 l 70 -260 a 120,120,0,0,0,2,-20 a 100,100,0,0,0,-200,0 a 120,120,0,0,0,2,20 l 70,260 a 30,30,0,0,0,25,20z" ></path>
                            </g>
                            <g class="note select-none" transform="translate(-209.99999999999991, 363.73066958946424)" >
                                <circle class="transition" style="transition:all 100ms ease-out;" fill="hsla(180,100%,40%,1)" r="85" ></circle>
                                <text class="transition" font-size="50" font-weight="bold" fill="white" >
                                    <tspan dy="5" text-anchor="middle" dominant-baseline="middle" >G</tspan>
                                </text>
                            </g>
                        </g>
                    </g>
                    <g class="keys" data-key="68" data-note="Ab4" data-color="Ab">
                        <g class="key cursor-pointer" >
                            <g class="petal" transform="rotate(240) translate(2,-120) " fill="#333" opacity="1" style="transition:all 100ms ease-out;" filter="url(#shadow)" >
                                <path d="M 0,0 a 30,30,0,0,0,25,-20 l 70 -260 a 120,120,0,0,0,2,-20 a 100,100,0,0,0,-200,0 a 120,120,0,0,0,2,20 l 70,260 a 30,30,0,0,0,25,20z" ></path>
                            </g>
                            <g class="note select-none" transform="translate(-363.73066958946424, 209.99999999999997)" >
                                <circle class="transition" style="transition:all 100ms ease-out;" fill="hsla(210,100%,40%,1)" r="85" ></circle>
                                <text class="transition" font-size="50" font-weight="bold" fill="white" >
                                    <tspan dy="5" text-anchor="middle" dominant-baseline="middle" >G#/Ab</tspan>
                                </text>
                            </g>
                        </g>
                    </g>
                    <g class="keys" data-key="69" data-note="A4" data-color="A">
                        <g class="key cursor-pointer" >
                            <g class="petal" transform="rotate(270) translate(2,-120) " fill="#fff" opacity="1" style="transition:all 100ms ease-out;" filter="url(#shadow)" >
                                <path d="M 0,0 a 30,30,0,0,0,25,-20 l 70 -260 a 120,120,0,0,0,2,-20 a 100,100,0,0,0,-200,0 a 120,120,0,0,0,2,20 l 70,260 a 30,30,0,0,0,25,20z" ></path>
                            </g>
                            <g class="note select-none" transform="translate(-420, 5.143516556418883e-14)" >
                                <circle class="transition" style="transition:all 100ms ease-out;" fill="hsla(240,100%,40%,1)" r="85" ></circle>
                                <text class="transition" font-size="50" font-weight="bold" fill="white" >
                                    <tspan dy="5" text-anchor="middle" dominant-baseline="middle" >A</tspan>
                                </text>
                            </g>
                        </g>
                    </g>
                    <g class="keys" data-key="70" data-note="Bb4" data-color="Bb">
                        <g class="key cursor-pointer" >
                            <g class="petal" transform="rotate(300) translate(2,-120) " fill="#333" opacity="1" style="transition:all 100ms ease-out;" filter="url(#shadow)" >
                                <path d="M 0,0 a 30,30,0,0,0,25,-20 l 70 -260 a 120,120,0,0,0,2,-20 a 100,100,0,0,0,-200,0 a 120,120,0,0,0,2,20 l 70,260 a 30,30,0,0,0,25,20z" ></path>
                            </g>
                            <g class="note select-none" transform="translate(-363.7306695894642, -210.00000000000006)" >
                                <circle class="transition" style="transition:all 100ms ease-out;" fill="hsla(270,100%,40%,1)" r="85" ></circle>
                                <text class="transition" font-size="50" font-weight="bold" fill="white" >
                                    <tspan dy="5" text-anchor="middle" dominant-baseline="middle" >A#/Bb</tspan>
                                </text>
                            </g>
                        </g>
                    </g>
                    <g class="keys" data-key="71" data-note="B4" data-color="B">
                        <g class="key cursor-pointer" >
                            <g class="petal" transform="rotate(330) translate(2,-120) " fill="#fff" opacity="1" style="transition:all 100ms ease-out;" filter="url(#shadow)" >
                                <path d="M 0,0 a 30,30,0,0,0,25,-20 l 70 -260 a 120,120,0,0,0,2,-20 a 100,100,0,0,0,-200,0 a 120,120,0,0,0,2,20 l 70,260 a 30,30,0,0,0,25,20z" ></path>
                            </g>
                            <g class="note select-none" transform="translate(-210.0000000000002, -363.7306695894642)" >
                                <circle class="transition" style="transition:all 100ms ease-out;" fill="hsla(300,100%,40%,1)" r="85" ></circle>
                                <text class="transition" font-size="50" font-weight="bold" fill="white" >
                                    <tspan dy="5" text-anchor="middle" dominant-baseline="middle" >B</tspan>
                                </text>
                            </g>
                        </g>
                    </g>

                    <g class="spiral pointer-events-none" >

                    </g>
                    <g class="controls" >

                        <g  class="tuner transition" aria-label="Calculated fundamental frequency">
                            <circle  class="transition" filter="url(#blur)" r="32" cy="0" fill="hsla(0,100%,48%,1)" style="transition: 500ms;"></circle>
                            <text id="OctNum" class="select-none" y="-67" font-size="28" fill="#ffffff">OCT 4</text>
                        </g>
                        <g class="customize opacity-20 hover-opacity-100 transition cursor-pointer v-popper--has-tooltip" aria-label="Customize colors sitewide" >
                            <circle r="32" cy="70" fill="#3333" ></circle>
                            <svg style="vertical-align:middle;" viewBox="0 0 32 32" width="1.2em" height="1.2em" font-size="42" x="-25" y="44" class="" >
                                <path fill="currentColor" d="m13.188 3l-.157.813l-.594 2.968a10 10 0 0 0-2.593 1.532l-2.906-1l-.782-.25l-.406.718l-2 3.438l-.406.719l.594.53l2.25 1.97C6.104 14.948 6 15.46 6 16s.105 1.05.188 1.563l-2.25 1.968l-.594.532l.406.718l2 3.438l.406.718l.782-.25l2.906-1a10 10 0 0 0 2.594 1.532l.593 2.968l.156.813h5.626l.156-.813l.593-2.968a10 10 0 0 0 2.594-1.532l2.907 1l.78.25l.407-.718l2-3.438l.406-.718l-.593-.532l-2.25-1.968C25.895 17.05 26 16.538 26 16c0-.54-.105-1.05-.188-1.563l2.25-1.968l.594-.531l-.406-.72l-2-3.437l-.406-.718l-.782.25l-2.906 1a10 10 0 0 0-2.593-1.532l-.594-2.968L18.812 3zm1.624 2h2.376l.5 2.594l.125.593l.562.188a8 8 0 0 1 3.031 1.75l.438.406l.562-.187l2.532-.875l1.187 2.031l-2 1.781l-.469.375l.157.594c.128.57.187 1.152.187 1.75s-.059 1.18-.188 1.75l-.125.594l.438.375l2 1.781l-1.188 2.031l-2.53-.875l-.563-.187l-.438.406a8 8 0 0 1-3.031 1.75l-.563.188l-.125.593l-.5 2.594h-2.375l-.5-2.594l-.124-.593l-.563-.188a8 8 0 0 1-3.031-1.75l-.438-.406l-.562.187l-2.531.875L5.875 20.5l2-1.781l.469-.375l-.156-.594A8 8 0 0 1 8 16c0-.598.059-1.18.188-1.75l.156-.594l-.469-.375l-2-1.781l1.188-2.031l2.53.875l.563.187l.438-.406a8 8 0 0 1 3.031-1.75l.563-.188l.124-.593zM16 11c-2.75 0-5 2.25-5 5s2.25 5 5 5s5-2.25 5-5s-2.25-5-5-5m0 2c1.668 0 3 1.332 3 3s-1.332 3-3 3s-3-1.332-3-3s1.332-3 3-3"></path>
                            </svg>
                        </g>
                    </g>
                    <g class="center" >
                        <circle r="3" fill="currentColor" ></circle>
                    </g>
                </g>
            </svg></div>      
        <div id="ins-bar-nav" class="ins-bar-nav"></div>
        <div id="slider-oct" class="slider-oct">
            <input type="range" id="OctSlider" min="1" max="7" step="1" value="4">
        </div>
 
        </div>
</div>
<script>
var ASPLASH = document.getElementById("app-splash");
var svg_logo = '<svg xmlns="http://www.w3.org/2000/svg" xml:space="preserve" width="1260px" height="435px" version="1.1" style="shape-rendering:geometricPrecision; text-rendering:geometricPrecision; image-rendering:optimizeQuality; fill-rule:evenodd; clip-rule:evenodd" viewBox="0 0 1260 435" xmlns:xlink="http://www.w3.org/1999/xlink"><defs><style type="text/css"><![CDATA[ .fil0 {fill:white} .fil1 {fill:red;fill-rule:nonzero}]]></style></defs><g id="Hamrah_x0020_Music"><metadata id="CorelCorpID_0Corel-Layer"/><path id="Hamrah_x0020_Logo" class="fil0" d="M127.17 0.22l127.28 127.28 825.53 0 180.13 180 -127.28 127.28 -127.28 -127.28 -825.57 0 -180.09 -180 127.28 -127.28zm215.13 277.78l-31.29 0 0 -55 -42.41 0 0 55 -31.29 0 0 -124.19 31.29 0 0 45.44 42.41 0 0 -45.44 31.29 0 0 124.19zm680.39 0l-31.29 0 0 -55 -42.41 0 0 55 -31.29 0 0 -124.19 31.29 0 0 45.44 42.41 0 0 -45.44 31.29 0 0 124.19zm-589.48 -30.42l0 -24.4c-6.1,0.64 -11.06,1.17 -14.82,1.63 -3.79,0.42 -7.48,1.31 -11.13,2.65 -3.16,1.1 -5.6,2.8 -7.38,5.03 -1.73,2.27 -2.62,5.28 -2.62,9.03 0,5.49 1.45,9.25 4.36,11.3 2.94,2.06 7.23,3.08 12.94,3.08 3.15,0 6.38,-0.74 9.68,-2.19 3.29,-1.45 6.27,-3.51 8.97,-6.13zm0 18.06c-2.49,2.09 -4.72,3.97 -6.67,5.64 -1.98,1.62 -4.61,3.29 -7.94,4.95 -3.23,1.6 -6.38,2.84 -9.46,3.69 -3.05,0.85 -7.34,1.27 -12.87,1.27 -10.28,0 -18.83,-3.47 -25.6,-10.41 -6.8,-6.94 -10.2,-15.65 -10.2,-26.21 0,-8.68 1.73,-15.69 5.17,-21 3.44,-5.35 8.4,-9.6 14.89,-12.72 6.56,-3.18 14.39,-5.41 23.5,-6.65 9.11,-1.24 18.9,-2.2 29.39,-2.91l0 -0.64c0,-6.41 -2.38,-10.87 -7.09,-13.31 -4.72,-2.45 -11.81,-3.69 -21.23,-3.69 -4.3,0 -9.29,0.78 -15,2.34 -5.71,1.56 -11.31,3.54 -16.77,5.95l-3.08 0 0 -28.19c3.61,-1.03 9.39,-2.27 17.44,-3.68 8.01,-1.42 16.13,-2.13 24.28,-2.13 20.07,0 34.67,3.33 43.85,10.02 9.18,6.7 13.75,16.9 13.75,30.64l0 79.4 -36.36 0 0 -12.36zm202.62 12.36l0 -58.15c0,-5.74 -0.11,-10.59 -0.32,-14.52 -0.22,-3.93 -0.82,-7.16 -1.88,-9.63 -1.03,-2.48 -2.66,-4.32 -4.86,-5.46 -2.19,-1.13 -5.24,-1.7 -9.21,-1.7 -2.8,0 -5.53,0.6 -8.26,1.81 -2.7,1.2 -5.67,2.94 -8.87,5.13l0 82.52 -36.37 0 0 -58.15c0,-5.67 -0.1,-10.48 -0.35,-14.45 -0.25,-4 -0.89,-7.23 -1.95,-9.7 -1.03,-2.48 -2.66,-4.32 -4.86,-5.46 -2.16,-1.13 -5.21,-1.7 -9.11,-1.7 -3.01,0 -5.92,0.71 -8.75,2.09 -2.87,1.38 -5.64,2.98 -8.37,4.85l0 82.52 -36.37 0 0 -116.45 36.37 0 0 12.9c5.96,-5.07 11.56,-9 16.8,-11.83 5.29,-2.84 11.21,-4.25 17.77,-4.25 7.12,0 13.39,1.7 18.78,5.06 5.43,3.4 9.54,8.47 12.37,15.16 6.99,-6.52 13.58,-11.51 19.78,-14.98 6.17,-3.51 12.48,-5.24 18.83,-5.24 5.42,0 10.24,0.85 14.53,2.58 4.29,1.74 7.94,4.32 10.92,7.79 3.26,3.72 5.67,8.15 7.3,13.32 1.63,5.14 2.45,11.87 2.45,20.15l0 75.79 -36.37 0zm141.79 -82.02l-3.01 0c-1.38,-0.5 -3.41,-0.89 -6.06,-1.13 -2.63,-0.25 -5.57,-0.36 -8.76,-0.36 -3.83,0 -7.83,0.57 -12.02,1.67 -4.22,1.09 -8.29,2.4 -12.26,3.93l0 77.91 -36.37 0 0 -116.45 36.37 0 0 16.69c1.66,-1.53 3.97,-3.44 6.95,-5.74 2.94,-2.34 5.63,-4.18 8.04,-5.56 2.66,-1.6 5.74,-2.94 9.25,-4.11 3.51,-1.13 6.81,-1.7 9.96,-1.7 1.18,0 2.49,0.03 3.94,0.11 1.45,0.07 2.8,0.17 3.97,0.31l0 34.43zm77.99 51.6l0 -24.4c-6.1,0.64 -11.06,1.17 -14.82,1.63 -3.79,0.42 -7.48,1.31 -11.13,2.65 -3.16,1.1 -5.6,2.8 -7.37,5.03 -1.74,2.27 -2.63,5.28 -2.63,9.03 0,5.49 1.46,9.25 4.36,11.3 2.95,2.06 7.23,3.08 12.94,3.08 3.16,0 6.38,-0.74 9.68,-2.19 3.3,-1.45 6.27,-3.51 8.97,-6.13zm0 18.06c-2.48,2.09 -4.72,3.97 -6.67,5.64 -1.98,1.62 -4.61,3.29 -7.94,4.95 -3.22,1.6 -6.38,2.84 -9.46,3.69 -3.05,0.85 -7.34,1.27 -12.87,1.27 -10.28,0 -18.82,-3.47 -25.59,-10.41 -6.81,-6.94 -10.21,-15.65 -10.21,-26.21 0,-8.68 1.73,-15.69 5.17,-21 3.44,-5.35 8.4,-9.6 14.89,-12.72 6.56,-3.18 14.39,-5.41 23.5,-6.65 9.11,-1.24 18.9,-2.2 29.39,-2.91l0 -0.64c0,-6.41 -2.38,-10.87 -7.09,-13.31 -4.72,-2.45 -11.8,-3.69 -21.23,-3.69 -4.29,0 -9.29,0.78 -15,2.34 -5.71,1.56 -11.31,3.54 -16.77,5.95l-3.08 0 0 -28.19c3.62,-1.03 9.39,-2.27 17.44,-3.68 8.01,-1.42 16.13,-2.13 24.28,-2.13 20.07,0 34.67,3.33 43.85,10.02 9.18,6.7 13.76,16.9 13.76,30.64l0 79.4 -36.37 0 0 -12.36z"/><path id="Music" class="fil1" d="M523.69 417.25l-21.24 0 0 -56.23 -15.44 36.28 -14.5 0 -15.44 -36.28 0 56.23 -20.07 0 0 -84.82 24.56 0 18.8 41.87 18.73 -41.87 24.6 0 0 84.82zm51.84 1.75c-11.4,0 -20.17,-2.76 -26.31,-8.26 -6.13,-5.51 -9.2,-13.56 -9.2,-24.15l0 -54.16 21.35 0 0 52.87c0,5.89 1.11,10.27 3.33,13.17 2.21,2.87 5.81,4.31 10.83,4.31 4.88,0 8.45,-1.38 10.75,-4.16 2.29,-2.76 3.44,-7.21 3.44,-13.32l0 -52.87 21.35 0 0 54.1c0,10.44 -2.99,18.47 -8.98,24.07 -5.97,5.6 -14.84,8.4 -26.56,8.4zm78.08 -0.23c-6.47,0 -12.17,-0.63 -17.09,-1.89 -4.92,-1.24 -9.47,-2.8 -13.69,-4.67l0 -20.16 1.93 0c4.26,3.6 8.92,6.36 14.04,8.3 5.11,1.93 10.07,2.9 14.89,2.9 1.21,0 2.8,-0.14 4.79,-0.39 2,-0.27 3.59,-0.68 4.8,-1.26 1.48,-0.65 2.74,-1.54 3.75,-2.69 1.03,-1.16 1.54,-2.68 1.54,-4.57 0,-2.12 -0.84,-3.85 -2.51,-5.19 -1.65,-1.32 -3.66,-2.29 -5.97,-2.9 -2.88,-0.75 -5.95,-1.47 -9.24,-2.15 -3.28,-0.68 -6.34,-1.52 -9.17,-2.51 -6.58,-2.32 -11.26,-5.43 -14.12,-9.33 -2.84,-3.91 -4.26,-8.81 -4.26,-14.7 0,-7.94 3.36,-14.36 10.07,-19.27 6.73,-4.92 15.11,-7.37 25.16,-7.37 5.06,0 10.08,0.5 15.07,1.53 4.98,1.03 9.45,2.41 13.4,4.16l0 19.39 -1.87 0c-3.15,-2.68 -6.98,-4.94 -11.51,-6.79 -4.53,-1.84 -9.17,-2.78 -13.96,-2.78 -1.85,0 -3.52,0.14 -5,0.39 -1.47,0.27 -3.03,0.78 -4.66,1.54 -1.32,0.58 -2.47,1.48 -3.42,2.66 -0.98,1.19 -1.46,2.51 -1.46,3.99 0,2.16 0.76,3.87 2.29,5.15 1.54,1.26 4.51,2.41 8.91,3.44 2.84,0.64 5.58,1.27 8.22,1.87 2.63,0.62 5.45,1.44 8.44,2.51 5.87,2.12 10.25,4.97 13.11,8.57 2.86,3.58 4.29,8.32 4.29,14.2 0,8.44 -3.3,15.2 -9.93,20.34 -6.61,5.11 -15.56,7.68 -26.84,7.68zm90.01 -1.52l-45.85 0 0 -14.82 12.25 0 0 -55.18 -12.25 0 0 -14.82 45.85 0 0 14.82 -12.25 0 0 55.18 12.25 0 0 14.82zm50.64 1.63c-12.72,0 -22.81,-3.85 -30.28,-11.55 -7.48,-7.7 -11.22,-18.51 -11.22,-32.47 0,-13.46 3.75,-24.17 11.24,-32.18 7.51,-7.99 17.6,-12 30.31,-12 3.37,0 6.42,0.2 9.11,0.57 2.7,0.38 5.26,0.91 7.73,1.59 1.95,0.58 4.05,1.36 6.32,2.35 2.28,0.98 4.13,1.83 5.53,2.55l0 20.24 -2.16 0c-1.03,-0.91 -2.32,-1.98 -3.87,-3.25 -1.58,-1.26 -3.33,-2.5 -5.31,-3.71 -1.96,-1.2 -4.14,-2.23 -6.51,-3.09 -2.38,-0.84 -4.87,-1.26 -7.45,-1.26 -3.07,0 -5.89,0.48 -8.46,1.45 -2.55,0.96 -5,2.65 -7.31,5.02 -2.12,2.16 -3.87,5.1 -5.21,8.77 -1.34,3.68 -2.02,8.01 -2.02,13.01 0,5.27 0.7,9.7 2.1,13.28 1.42,3.58 3.24,6.47 5.54,8.67 2.19,2.12 4.65,3.66 7.37,4.61 2.7,0.95 5.42,1.42 8.1,1.42 2.83,0 5.49,-0.47 8.04,-1.38 2.54,-0.91 4.7,-1.95 6.43,-3.07 1.91,-1.15 3.58,-2.34 5.02,-3.54 1.44,-1.21 2.7,-2.28 3.75,-3.21l1.95 0 0 19.91c-1.56,0.72 -3.37,1.54 -5.41,2.47 -2.04,0.93 -4.16,1.71 -6.32,2.35 -2.66,0.8 -5.13,1.4 -7.45,1.83 -2.31,0.41 -5.5,0.62 -9.56,0.62z"/></g></svg>';

if (HA_SVG && ASPLASH && svg_logo) {ASPLASH.innerHTML = svg_logo;}

window.HM_RemoveSplash = function () {
    if (window.HM_SPLASH_REMOVED || !window.HM_APP_READY) {
        return;
    }

    var splash = document.getElementById("app-splash");

    if (!splash) {
        window.HM_SPLASH_REMOVED = true;
        return;
    }

    window.HM_SPLASH_REMOVED = true;

    if (window.HM_MODERN_CSS_READY) {
        splash.className += " splash-hide";

        window.setTimeout(function () {
            if (splash.parentNode) {
                splash.parentNode.removeChild(splash);
            }
        }, 750);
    } else {
        if (splash.parentNode) {
            splash.parentNode.removeChild(splash);
        }
    }
};


</script>
<script>
(function () {

    self._next = self._next || [];
    var SN = self._next;
    SN.user = SN.user || { loggedIn: false };
    SN.user.fv = SN.user.fv || [];

    /* API Helper: Checks the primary server via Ping first; if it fails, falls back to the Web TV API. */
    SN.apiBase = "";
    SN.apiMode = "checking";
    SN.loginEnabled = true;
    SN.apiReady = false;
    SN.thumbBase = "https://hamrahang.ir/thumb/";
    SN.cdnBase = "https://cdn.hamrahang.ir";
    SN.cdnMp3 = "https://cdn.hamrahang.ir/mp3/";
    SN.apiReadyCallbacks = [];

    SN.onAPIReady = function (callback) {
        if (SN.apiReady) { callback(); }
        else { SN.apiReadyCallbacks.push(callback); }
    };

    SN.initAPI = function () {
        var mainPing = "https://hamrahang.ir/app/ping";
        var mainBase = "https://hamrahang.ir/";
    
        var pageProtocol = location.protocol === "https:"
            ? "https:"
            : "http:";
    
        var isTvHost = location.hostname.toLowerCase() === "tv.hamrahang.ir";
    
        var fallbackBase = pageProtocol + "//tv.hamrahang.ir/tv-api.php/";
    
        var finished = false;
        var xhr = new XMLHttpRequest();
        var timer = null;
    
        function finish(useMain) {
            if (finished) { return; }
            finished = true;
    
            if (timer) {
                clearTimeout(timer);
            }
    
            /*
             * HTTP + Main Ping success:
             * Redirect the TV website to HTTPS before starting the SPA.
             */
            if (useMain && isTvHost && pageProtocol === "http:") {
                var secureUrl = "https://tv.hamrahang.ir" +
                    (location.pathname || "/") +
                    (location.search || "") +
                    (location.hash || "");
    
                try {
                    location.replace(secureUrl);
                    return;
                } catch (e) {
                    log("HTTPS redirect failed:", e);
                }
            }
    
            if (useMain) {
                SN.apiBase = mainBase;
                SN.apiMode = "main";
                SN.loginEnabled = true;
    
                SN.thumbBase = "https://cdn.hamrahang.ir/thumb/";
                SN.cdnBase = "https://cdn.hamrahang.ir";
                SN.cdnMp3 = "https://cdn.hamrahang.ir/mp3/";
    
            } else {
                SN.apiBase = fallbackBase;
                SN.apiMode = "fallback";
                SN.loginEnabled = false;
    
                SN.thumbBase = pageProtocol + "//cdn.hamrahang.ir/thumb/";
                SN.cdnBase = pageProtocol + "//cdn.hamrahang.ir";
                SN.cdnMp3 = pageProtocol + "//cdn.hamrahang.ir/mp3/";
    
                try {
                    if (document.body.className.indexOf("api-fallback") < 0) {
                        // document.body.className += " api-fallback";
                    }
                } catch (e) {}
            }
    
            SN.apiReady = true;
    
            log(
                "API mode:",
                SN.apiMode,
                SN.apiBase,
                "protocol:",
                pageProtocol,
                "thumb:",
                SN.thumbBase
            );
    
            var callbacks = SN.apiReadyCallbacks || [];
            SN.apiReadyCallbacks = [];
    
            for (var i = 0; i < callbacks.length; i++) {
                try {
                    callbacks[i]();
                } catch (e) {
                    log(e);
                }
            }
        }
    
        /*
         * Local / external host:
         * Keep the existing local API behavior.
         */
        if (!/(^|\.)scorika\.ir$/i.test(location.hostname)) {
            SN.apiBase = "/api/";
            SN.apiMode = "local";
            SN.loginEnabled = true;
    
            SN.thumbBase = "https://hamrahang.ir/thumb/";
            SN.cdnBase = "https://cdn.hamrahang.ir";
            SN.cdnMp3 = "https://cdn.hamrahang.ir/mp3/";
    
            SN.apiReady = true;
    
            var localCallbacks = SN.apiReadyCallbacks || [];
            SN.apiReadyCallbacks = [];
    
            for (var li = 0; li < localCallbacks.length; li++) {
                try {
                    localCallbacks[li]();
                } catch (e) {
                    log(e);
                }
            }
    
            return;
        }
    
        /*
         * Check the main API first.
         */
        xhr.onreadystatechange = function () {
            if (xhr.readyState !== 4 || finished) {
                return;
            }
    
            if (xhr.status >= 200 && xhr.status < 300) {
                try {
                    var ping = parseJSON(xhr.responseText);
    
                    if (ping && ping.status === "ok") {
                        finish(true);
                        return;
                    }
                } catch (e) {}
            }
    
            finish(false);
        };
    
        xhr.onerror = function () {
            finish(false);
        };
    
        timer = setTimeout(function () {
            try {
                xhr.abort();
            } catch (e) {}
    
            finish(false);
        }, 6000);
    
        try {
            xhr.open("GET", mainPing, true);
            xhr.send(null);
        } catch (e) {
            finish(false);
        }
    };

    function gu(td) {
        if (!SN.apiReady || !SN.loginEnabled) {
            log("User API unavailable:", SN.apiMode);
            return;
        }
        var xhr = new XMLHttpRequest();
        xhr.open(
            "GET",
            SN.apiBase + "?_qjs=ui&" + td,
            true
        );
        xhr.onreadystatechange = function () {
            if (xhr.readyState !== 4) {return;}
            if (xhr.status >= 200 && xhr.status < 300) {
                var jd;
                try {
                    jd = parseJSON(xhr.responseText);
                } catch (e) {
                    log("Invalid JSON response");
                    return;
                }
                SN.user = jd;
                log(jd);
            } else {
                log("Response status: " + xhr.status);
            }
        };
        xhr.onerror = function (){log("Network error");};
        xhr.send(null);
    }

})(); 
</script>
<script>
    // Helpers
    // Safe Console Logger: Modern + Legacy Browser Support
    // Safe Logger: Console + Optional TV Debug Panel
    function log() {
        var c, fn, args, i;
        var tvLogger, panelMessage, value;
    
        args = [];
        panelMessage = "";
    
        // Collect arguments for console and debug panel
        for (i = 0; i < arguments.length; i++) {
            value = arguments[i];
            args.push(value);
    
            try {
                panelMessage += (i > 0 ? " " : "") + String(value);
            } catch (e0) {
                panelMessage += (i > 0 ? " " : "") + "[unprintable]";
            }
        }
    
        // Console logging (if supported)
        try {
            c = window.console;
    
            if (c && typeof c.log === "function") {
                fn = c.log;
    
                try {
                    fn.apply(c, args);
                } catch (e1) {
                    for (i = 0; i < args.length; i++) {
                        try {
                            fn.call(c, String(args[i]));
                        } catch (e2) {}
                    }
                }
            }
        } catch (e3) {}
    
        // TV Debug Panel (optional)
        try {
            tvLogger = window.tvlog;
    
            if (typeof tvLogger === "function") {
                tvLogger(panelMessage);
            }
        } catch (e4) {}
    }
    // ID Selector: Modern + Legacy (getElementById is ES3-safe on TVs)
    function getById(id) {
        if (!id) { return null; }
        try {
            if (document.getElementById) {
                return document.getElementById(id) || null;
            }
        } catch (eId) {}
        return null;
    }

    // Class Selector: Modern + Legacy Browser Support
    function getByClass(className, root) {
        var ctx, elements, i, cls;
    
        if (!className) {
            return null;
        }
    
        /* Resolve root: ID or DOM Element */
        ctx = document;
    
        if (root) {
            if (typeof root === "string") {
                ctx = getById(root);
            } else if (root.nodeType === 1) {
                ctx = root;
            } else {
                return null;
            }
    
            if (!ctx) {
                return null;
            }
        }
    
        /* Legacy: getElementsByClassName */
        if (ctx.getElementsByClassName) {
            try {
                elements = ctx.getElementsByClassName(className);
                if (elements && elements.length) {
                    return elements[0];
                }
            } catch (eG) {}
        }
    
        /* Fallback: getElementsByTagName */
        try {
            elements = ctx.getElementsByTagName("*");
        } catch (eT) {
            return null;
        }
    
        for (i = 0; i < elements.length; i++) {
            cls = elements[i].className;
    
            if (typeof cls === "string" &&
                (" " + cls + " ").indexOf(" " + className + " ") !== -1) {
                return elements[i];
            }
        }
    
        return null;
    }

    // Get All Elements By Class: Modern + Legacy Browser Support
    function getAllByClass(className, root) {
        var el, elements, i, cls;
        var ctx = root || document;
    
        if (!className) return [];
    
        // Modern: querySelectorAll
        if (ctx.querySelectorAll) {
            try {
                el = ctx.querySelectorAll("." + className);
                if (el) return el;
            } catch (e) {}
        }
    
        // Legacy: getElementsByClassName
        if (ctx.getElementsByClassName) {
            try {
                el = ctx.getElementsByClassName(className);
                if (el) return el;
            } catch (e) {}
        }
    
        // Fallback: Manual class search
        elements = ctx.getElementsByTagName("*");
        el = [];
    
        for (i = 0; i < elements.length; i++) {
            cls = elements[i].className;
    
            if (typeof cls === "string" &&
                (" " + cls + " ").indexOf(" " + className + " ") !== -1) {
                el.push(elements[i]);
            }
        }
    
        return el;
    }

    function getByTag(tagName, root) {
        var ctx, elements;
    
        if (!tagName) {
            return null;
        }
    
        /* Resolve root: ID or DOM Element */
        ctx = document;
    
        if (root) {
            if (typeof root === "string") {
                ctx = getById(root);
            } else if (root.nodeType === 1 || root.nodeType === 9) {
                ctx = root;
            } else {
                return null;
            }
    
            if (!ctx) {
                return null;
            }
        }
    
        /* Legacy: getElementsByTagName */
        try {
            elements = ctx.getElementsByTagName(tagName);
            if (elements && elements.length) {
                return elements[0];
            }
        } catch (e) {}
    
        return null;
    }
    
    function getIcon(icon, name) {
        return window.HA_SVG && typeof icon === "string" ? icon : '<img src="/assets/' + name + '.png">';
    }

    // Object Assign: Native + Legacy Fallback
    var assignObject = Object.assign;
    if (typeof assignObject !== "function") {
        assignObject = function(target) {
            if (target == null) {
                throw new TypeError('Cannot convert undefined or null to object');
            }

            var to = Object(target);

            for (var i = 1; i < arguments.length; i++) {
                var source = arguments[i];
                if (source == null) {continue;}

                for (var key in Object(source)) {
                    if (Object.prototype.hasOwnProperty.call(source, key)) {
                        to[key] = source[key];
                    }
                }
            }

            return to;
        };
    }
    
    // Array Checker: Modern + Legacy Browser Support
    var isArray = Array.isArray;
    if (typeof isArray !== "function") {
        isArray = function(value) {
            return Object.prototype.toString.call(value) === "[object Array]";
        };
    }
    if (typeof Array.prototype.findIndex !== "function") {
        Array.prototype.findIndex = function (predicate) {
            var i, len = this.length >>> 0;
            for (i = 0; i < len; i++) {
                if (predicate(this[i], i, this)) { return i; }
            }
            return -1;
        };
    }

    /* Push array-like into target. Prefer push.apply for real arrays;
       always loop for NodeList / host objects / failures (Maple-safe). */
    function pushAll(target, source) {
        var i, n;
        if (!target || source == null) { return target; }
        n = source.length;
        if (typeof n !== "number") { return target; }

        if (isArray(source) && typeof target.push === "function") {
            try {
                if (n > 0) {
                    target.push.apply(target, source);
                }
                return target;
            } catch (e) {}
        }

        for (i = 0; i < n; i++) {
            target.push(source[i]);
        }
        return target;
    }

    // Back / Forward
    var BTNback = getByClass("back");
    var BTNforward = getByClass("forward");

    if (BTNback) {
        BTNback.addEventListener("click", function (ev) {
            if (ev) {
                if (ev.preventDefault) { ev.preventDefault(); }
                if (ev.stopPropagation) { ev.stopPropagation(); }
            }
            if (window.location.pathname.indexOf('/favorites/') === 0) {
                return false;
            }
            /* In-app stack only — never window.history.back() (exits TV widget) */
            var store = (typeof self !== "undefined" && self._next) ? self._next : (window._next || null);
            if (store && typeof store.goBack === "function") {
                store.goBack();
            }
            return false;
        }, false);
    }

    /* No forward control on TV UI */
    if (BTNforward) {
        BTNforward.style.display = "none";
    }
</script>
<script>
// Main Application
(function(root){

    //var OA = (typeof assignObject === "function") ? assignObject : function (t) { return t; };
    
    root.HMAPI = root.HMAPI || {};
    var HMAPI = root.HMAPI;

    // Logging helpers must exist before MusicXML/SoundFont initialization.
    HMAPI.log = function(message, type, duration) {
        var container = document.getElementById('log-container');
        if (!container) {
            container = document.createElement('div');
            container.id = 'log-container';
            document.body.appendChild(container);
        }

        var el = document.createElement('div');
        el.className = 'hmapi-log ' + (type || 'info');
        el.textContent = message;

        container.appendChild(el);
        window.setTimeout(function() {
            if (el.parentNode) el.parentNode.removeChild(el);
        }, duration == null ? 3000 : duration);
    };
    HMAPI.info = function(message) { HMAPI.log(message, 'info'); };
    HMAPI.warn = function(message) { HMAPI.log(message, 'warn'); };
    HMAPI.error = function(message) { HMAPI.log(message, 'error'); };
    
    self._next = Array.isArray(self._next) ? self._next : [];
    var SN=self._next;
    HMAPI.SN = SN;
    
    function $(selector) {
        if (!selector) return null;
        var firstChar = selector.charAt(0);

        if (firstChar === "#") return document.getElementById(selector.slice(1));
        if (firstChar === ".") {
            var elems = document.getElementsByClassName(selector.slice(1));
            return elems.length ? elems[0] : null;
        }
        return (document.querySelector) ? document.querySelector(selector) : null;
    }
    
    function OA(target) {
        if (target == null) {
            return target;
        }
    
        var to = Object(target);
        var i, nextSource, key;
    
        for (i = 1; i < arguments.length; i++) {
            nextSource = arguments[i];
            if (nextSource != null) {
                for (key in nextSource) {
                    if (Object.prototype.hasOwnProperty.call(nextSource, key)) {
                        to[key] = nextSource[key];
                    }
                }
            }
        }
        return to;
    }
    
    function AC(parent) {
        if (!parent) return;
        for (var i = 1; i < arguments.length; i++) {
            var child = arguments[i];
            if (child) {
                parent.appendChild(child);
            }
        }
    }

    function getEntityList(type) {
        var table = SN[type];
        if (!table || typeof table !== 'object') return [];
        return Object.keys(table).map(function(id) {
            return table[id];
        }).filter(function(item) {
            return item && typeof item === 'object' && item.id != null;
        });
    }

    // Return only records requested through the paged resq list.
    // Other cached records (for example Home's Top books) must not leak into page 1.
    function getPagedEntityList(type) {
        const ids = SN['resq_' + type];
        if (!Array.isArray(ids)) return [];
        return ids.map(function(id) {
            return SN[type] ? SN[type][id] : null;
        }).filter(Boolean);
    }


    function sortSongsByName(arr) {
        if (!arr || !arr.length) return arr;
    
        arr.sort(function (a, b) {
    
            // تشخیص تمرین
            var aIsExercise = a.name && a.name.indexOf('Exercise') === 0;
            var bIsExercise = b.name && b.name.indexOf('Exercise') === 0;
    
            if (aIsExercise && !bIsExercise) return 1;
            if (!aIsExercise && bIsExercise) return -1;
    
            // نام قابل مقایسه
            var aName = (entityName(a, 'fa') || a.name || '').trim();
            var bName = (entityName(b, 'fa') || b.name || '').trim();
    
            aName = aName.toLowerCase();
            bName = bName.toLowerCase();
    
            if (aName < bName) return -1;
            if (aName > bName) return 1;
            return 0;
        });
    
        return arr;
    }
    
    function lazyLoad(){
        var imgs = document.getElementsByClassName('lazy');
        var i, ds;
    
        for (i = 0; i < imgs.length; i++) {
            ds = imgs[i].getAttribute('data-src');
    
            if (ds && !imgs[i].getAttribute('src')) {
                imgs[i].setAttribute('src', ds);
            }
        }
    }
    
    var CRPS = (function () {

        var root = null;
        var input = null;
        var results = null;
        var active = false;
        var lastSQ = null;

        function init() {
            if (root) return;

            root = document.createElement('div');
            root.id = 'search';
            root.style.display = 'none';

            root.innerHTML =
                '<div class="search-header">' +
                    '<button class="search-close arrow-btn">✕</button>' +
                    '<input type="text" class="search-input" placeholder="Search..." />' +
                    '<button class="search-btn">Search</button>' +
                '</div>' +
                '<div class="search-results"></div>';

            document.body.appendChild(root);

            input = root.querySelector('.search-input');
            results = root.querySelector('.search-results');

            bind();
        }

        function bind() {
            root.querySelector('.search-close')
                .addEventListener('click', close);
        
            root.querySelector('.search-btn')
                .addEventListener('click', submit);
        
            /*input.addEventListener('keydown', function (e) {
                if (e.keyCode === 13) {
                    this.focus();
                }
            });*/
            input.addEventListener('keydown', function (e) {
                if (e.keyCode === 13) submit();
                if (e.keyCode === 27) close();
            });
        }

        function open() {
            init();
            active = true;
            root.style.display = 'block';
            input.value = lastSQ || '';
            results.innerHTML = '';
            input.focus();
            
        }

        function close() {
            active = false;
            root.style.display = 'none';
        }

        function submit() {
            var q = input.value.trim();
            if (!q) return;
            lastSQ = q;
            close();
            chp('/search/' + encodeURIComponent(q));
        }

        function renderResults(data) {
            results.innerHTML = '';

            if (!data || !data.length) {
                results.innerHTML = '<p>No results found</p>';
                return;
            }

            for (var i = 0; i < data.length; i++) {
                var e = data[i];

                var a = document.createElement('a');
                a.href = '/book/' + e.id + '/' + e.url;
                a.className = 'search-item';
                a.innerHTML = entityName(e, 'fa') || e.name || '';

                (function(el){
                    el.addEventListener('click', function(ev){
                        if (ev.preventDefault) ev.preventDefault();
                        chp(el.href);
                        CRPS.close();
                        return false;
                    });
                })(a);

                results.appendChild(a);
            }
        }

        function search(q) {
            results.innerHTML = '<p>Searching for: ' + q + '</p>';
        }

        function onType() {
            var q = input.value.trim();
            if (q.length < 2) return;
            search(q);
        }

        function debounce(fn, t) {
            var timer;
            return function () {
                clearTimeout(timer);
                timer = setTimeout(fn, t);
            };
        }

        return {
            open: open,
            close: close,
            submit: submit,
            isActive: function () { return active; }
        };

    })();

    function getJSON(url, callback) {
        var xhr = new XMLHttpRequest();
        xhr.open("GET", url, true);
        xhr.onreadystatechange = function() {
            if (xhr.readyState === 4) {
                if (xhr.status >= 200 && xhr.status < 300) {
                    try {
                        var data = JSON.parse(xhr.responseText);
                        callback(null, data);
                    } catch (e) {
                        callback(e, null);
                    }
                } else {
                    callback(new Error("Response status: " + xhr.status), null);
                }
            }
        };
        xhr.send();
    }


    /* Shared account layer. Keep API actions/payloads aligned with Hamrahang.
       Web storage uses hm_ keys; the stable installation ID remains did. */
    SN.user = SN.user && !Array.isArray(SN.user) ? SN.user : {loggedIn:false};
    SN.accessToken = SN.accessToken || null;
    function hmReadJSON(key,fallback){try{var v=localStorage.getItem(key);return v?JSON.parse(v):fallback;}catch(e){return fallback;}}
    function hmWriteJSON(key,value){try{localStorage.setItem(key,JSON.stringify(value));return true;}catch(e){return false;}}
    function hmReadSettings(){
        var v=hmReadJSON('hm_settings',null);
        if(!v){v=hmReadJSON('scorika_settings',{})||{};hmWriteJSON('hm_settings',v);try{localStorage.removeItem('scorika_settings');}catch(e){}}
        return v||{};
    }
    function LoadProfile(){
        SN.profile=SN.profile||{};
        SN.profile.favorite=SN.profile.favorite||hmReadFavorites();
        SN.profile.history=SN.profile.history||hmReadHistory();
        return SN.profile;
    }
    function SaveProfile(){hmSaveUserData();}
    async function LoadUserFromAPI(userId,callback){
        try{
            var result=await gja({a:'get_user',id:userId});
            if(!result||!result.user){if(callback)callback(false);return false;}
            var u=result.user;
            SN.user=Object.assign(SN.user||{},{id:u.id,name:u.name,first_name:u.url,last_name:u.other,email:u.email,act:u.act,photo:u.photo,meta:{join:u.join,tmb:u.tmb},loggedIn:true});
            PersistUserSession(SN.user,SN.accessToken,localStorage.getItem('hm_rftk'));
            if(callback)callback(true);return true;
        }catch(error){if(callback)callback(false);return false;}
    }
    function hmReadFavorites(){var v=hmReadJSON('hm_favorites',{});return {song:Array.isArray(v.song)?v.song:[],book:Array.isArray(v.book)?v.book:[],author:Array.isArray(v.author)?v.author:[]};}
    function hmReadHistory(){var v=hmReadJSON('hm_history',[]);return Array.isArray(v)?v.filter(function(x){return x&&x.type==='song'&&Number(x.id)>0;}):[];}
    SN.profile=SN.profile||{};SN.profile.favorite=SN.profile.favorite||hmReadFavorites();SN.profile.history=SN.profile.history||hmReadHistory();
    function hmSaveUserData(){hmWriteJSON('hm_favorites',SN.profile.favorite||{song:[],book:[],author:[]});hmWriteJSON('hm_history',SN.profile.history||[]);}
    function hmPost(qjs,payload,withAuth){return new Promise(function(resolve){
        var xhr=new XMLHttpRequest();xhr.open('POST','/?_qjs='+encodeURIComponent(qjs),true);
        xhr.setRequestHeader('Content-Type','application/json; charset=utf-8');
        if(withAuth&&SN.accessToken)xhr.setRequestHeader('Authorization','Bearer '+SN.accessToken);
        xhr.onreadystatechange=function(){if(xhr.readyState!==4)return;var data;try{data=JSON.parse(xhr.responseText||'{}');}catch(e){data={error:'invalid_response'};}resolve(data||{error:'empty_response'});};
        xhr.onerror=function(){resolve({error:'network_error'});};xhr.send(JSON.stringify(payload||{}));
    });}
    function gjl(q,callback,_retried){
        hmPost('ual',q,!!SN.accessToken).then(async function(result){
            if(result&&result.error==='unauthorized'&&!_retried&&q&&q.a!=='refresh_session'){
                SN.accessToken=null;
                if(await EnsureAccessToken()){gjl(q,callback,true);return;}
            }
            if(typeof callback==='function')callback(!(result&&result.error),result||null);
        });
    }
    async function gja(q,_retried){
        if(!SN.accessToken)await EnsureAccessToken();
        var result=await hmPost('uac',{q:q},true);
        if(result&&result.error&& !_retried && (result.error==='unauthorized'||result.error==='invalid_session')){
            SN.accessToken=null;
            if(await EnsureAccessToken())return gja(q,true);
        }
        if(result&&result.error)throw new Error(result.error);
        return result;
    }
    function hmUal(action,fields){
        return new Promise(function(resolve){gjl(Object.assign({a:action},fields||{}),function(ok,result){resolve(result||{error:ok?'empty_response':'network_error'});});});
    }
    function hmUac(action,type,ids,items){
        var q={a:action};if(type)q.p=type;if(Array.isArray(ids))q.q=ids;if(items!==undefined)q.items=items;
        return gja(q).catch(function(error){return {error:error&&error.message?error.message:'request_failed'};});
    }
    function GenerateRandomToken(bytes){var a=new Uint8Array(bytes);if(window.crypto&&window.crypto.getRandomValues)window.crypto.getRandomValues(a);else for(var i=0;i<bytes;i++)a[i]=Math.floor(Math.random()*256);var h='';for(var j=0;j<a.length;j++)h+=('0'+a[j].toString(16)).slice(-2);return h;}
    function GetOrCreateDeviceId(){var id=null;try{id=localStorage.getItem('did');}catch(e){}if(!id){id=GenerateRandomToken(32);try{localStorage.setItem('did',id);}catch(e){}}return id;}
    function PersistUserSession(d,access,refresh){
        d=d||{};SN.user={id:d.id||null,name:d.name||'',first_name:d.first_name||'',last_name:d.last_name||'',email:d.email||'',act:d.act,meta:d.meta||null,photo:d.photo||(d.meta&&(d.meta.photo||d.meta.tmb))||null,devices:Array.isArray(d.devices)?d.devices:((SN.user&&SN.user.devices)||[]),loggedIn:true};
        SN.accessToken=access||SN.accessToken||null;
        hmWriteJSON('hm_user',{id:SN.user.id,name:SN.user.name,first_name:SN.user.first_name,last_name:SN.user.last_name,email:SN.user.email,act:SN.user.act,meta:SN.user.meta,photo:SN.user.photo});
        if(refresh){try{localStorage.setItem('hm_rftk',refresh);}catch(e){}}
    }
    async function EnsureAccessToken(){
        if(SN.accessToken)return true;var refresh=null;try{refresh=localStorage.getItem('hm_rftk');}catch(e){}
        if(!refresh)return false;var r=await hmUal('refresh_session',{refresh_token:refresh,did:GetOrCreateDeviceId()});
        if(!r||r.error||!r.access_token)return false;
        PersistUserSession({id:r.id_user,name:r.user_name,first_name:r.first_name,last_name:r.last_name,email:r.email,act:r.act,meta:r.meta,photo:r.photo},r.access_token,r.refresh_token||refresh);return true;
    }
    function hmMergeFavorites(a,b){var o={song:[],book:[],author:[]};['song','book','author'].forEach(function(t){var seen={};(a&&Array.isArray(a[t])?a[t]:[]).concat(b&&Array.isArray(b[t])?b[t]:[]).forEach(function(id){id=Number(id);if(id>0&&!seen[id]){seen[id]=true;o[t].push(id);}});});return o;}
    function hmMergeHistory(a,b){var m={};(Array.isArray(a)?a:[]).concat(Array.isArray(b)?b:[]).forEach(function(x){if(!x||x.type!=='song'||Number(x.id)<=0)return;var id=Number(x.id),at=Number(x.at)||0;if(!m[id]||at>m[id].at)m[id]={id:id,type:'song',at:at};});return Object.keys(m).map(function(k){return m[k];}).sort(function(x,y){return y.at-x.at;}).slice(0,50);}
    async function SoftPullFavorites(){if(!await EnsureAccessToken())return false;var r=await hmUac('get_favorites');if(!r||r.error)return false;SN.profile.favorite=hmMergeFavorites(SN.profile.favorite,r.favorites||{});hmSaveUserData();return true;}
    async function SoftPullHistory(){if(!await EnsureAccessToken())return false;var r=await hmUac('get_history');if(!r||r.error)return false;SN.profile.history=hmMergeHistory(SN.profile.history,r.history||[]);hmSaveUserData();return true;}
    async function ManualSyncFavorites(){if(!await EnsureAccessToken())return false;var r=await hmUac('sync_favorites',null,null,SN.profile.favorite);if(!r||r.error)return false;SN.profile.favorite=hmMergeFavorites(SN.profile.favorite,r.favorites||{});hmSaveUserData();return true;}
    async function ManualSyncHistory(){if(!await EnsureAccessToken())return false;var r=await hmUac('sync_history',null,null,SN.profile.history);if(!r||r.error)return false;var p=await hmUac('get_history');if(p&&!p.error)SN.profile.history=hmMergeHistory(SN.profile.history,p.history||[]);hmSaveUserData();return true;}
    async function CheckLoginStatus(done){
        var refresh=null,cached=null;try{refresh=localStorage.getItem('hm_rftk');cached=hmReadJSON('hm_user',null);}catch(e){}
        SN.user=cached&&refresh?Object.assign({loggedIn:true,devices:[]},cached):{loggedIn:false};
        if(!refresh){if(done)done();return;}
        var r=await hmUal('refresh_session',{refresh_token:refresh,did:GetOrCreateDeviceId()});
        if(!r||r.error||!r.access_token){
            if(r&&['invalid_session','account_disabled','missing_fields'].indexOf(r.error)>=0){SN.user={loggedIn:false};SN.accessToken=null;try{localStorage.removeItem('hm_rftk');localStorage.removeItem('hm_user');}catch(e){}}
            if(done)done();return;
        }
        PersistUserSession({id:r.id_user,name:r.user_name,first_name:r.first_name,last_name:r.last_name,email:r.email,act:r.act,meta:r.meta,photo:r.photo},r.access_token,r.refresh_token||refresh);
        await LoadUserFromAPI(SN.user.id);
        await Promise.all([SoftPullFavorites(),SoftPullHistory()]);await ManualSyncHistory();if(done)done();
    }
    async function LogoutUser(){var refresh=null;try{refresh=localStorage.getItem('hm_rftk');}catch(e){}if(refresh)await hmUal('logout',{refresh_token:refresh,did:GetOrCreateDeviceId()});SN.user={loggedIn:false};SN.accessToken=null;try{localStorage.removeItem('hm_rftk');localStorage.removeItem('hm_user');}catch(e){}}
    function hmAddHistorySong(id){id=Number(id);if(id<=0)return;SN.profile.history=hmMergeHistory(SN.profile.history,[{id:id,type:'song',at:Math.floor(Date.now()/1000)}]);hmSaveUserData();if(SN.user&&SN.user.loggedIn)hmUac('sync_history',null,null,SN.profile.history);}
    window.ScorikaRecordSongPlay=hmAddHistorySong;
    function hmIsFavorite(type,id){var a=SN.profile.favorite&&SN.profile.favorite[type];return Array.isArray(a)&&a.map(Number).indexOf(Number(id))>=0;}
    function hmFavoriteButton(type,item){
        if(!item)return null;var b=OA(document.createElement('button'),{className:'hm-favorite-button',type:'button'});
        function paint(){var active=hmIsFavorite(type,item.id);b.classList.toggle('is-active',active);b.textContent=active?'♥ In favorites':'♡ Add to favorites';b.setAttribute('aria-label',active?'Remove from favorites':'Add to favorites');b.title=active?'Remove from favorites':'Add to favorites';}paint();
        b.addEventListener('click',async function(){var active=hmIsFavorite(type,item.id),f=hmReadFavorites();f[type]=active?f[type].filter(function(x){return Number(x)!==Number(item.id);}):f[type].concat([Number(item.id)]);SN.profile.favorite=f;hmSaveUserData();paint();if(SN.user&&SN.user.loggedIn){var r=await hmUac(active?'fav_remove':'fav_add',type,[Number(item.id)]);if(r&&r.error)console.warn('Favorite sync failed:',r.error);}});
        return b;
    }
    async function AttemptPasswordLogin(username,password){var r=await hmUal('login_password',{username:username,password:password,did:GetOrCreateDeviceId(),device_type:'webapp'});if(!r||r.error||!r.access_token)return r||{error:'network_error'};PersistUserSession({id:r.id_user,name:r.user_name,first_name:r.first_name,last_name:r.last_name,email:r.email,act:r.act,meta:r.meta,photo:r.photo,devices:r.devices},r.access_token,r.refresh_token);await LoadUserFromAPI(SN.user.id);await Promise.all([SoftPullFavorites(),SoftPullHistory()]);await ManualSyncHistory();return r;}
    function hmMsg(host,text,error){host.textContent=text||'';host.className='hm-account-message '+(text?(error?'is-error':'is-ok'):'');}
    function hmInput(type,placeholder,value){var x=OA(document.createElement('input'),{className:'input focusable',type:type,placeholder:placeholder});x.value=value||'';return x;}
    function RenderAuthForm(host){
        var form=OA(document.createElement('div'),{className:'hm-account-form'}),msg=OA(document.createElement('div'),{className:'hm-account-message'}),mode='login';
        var username=hmInput('text','Username or email',''),email=hmInput('email','Email address',''),newName=hmInput('text','Username (optional)',''),pass=hmInput('password','Password',''),confirm=hmInput('password','Confirm password','');
        var submit=OA(document.createElement('button'),{className:'btn btn-model-1',type:'button'}),switcher=OA(document.createElement('button'),{className:'hm-auth-link',type:'button'}),forgot=OA(document.createElement('button'),{className:'hm-auth-link',type:'button',innerHTML:'Forgot password?'}),resend=OA(document.createElement('button'),{className:'hm-auth-link',type:'button',innerHTML:'Resend verification email'}),links=OA(document.createElement('div'),{className:'hm-auth-switch'});
        links.append(switcher,forgot,resend);
        function show(el,on){el.style.display=on?'':'none';}
        function paint(){hmMsg(msg,'',false);show(username,mode==='login');show(email,mode!=='login');show(newName,mode==='register');show(pass,mode!=='forgot');show(confirm,mode==='register');show(forgot,mode==='login');show(resend,mode!=='forgot');submit.textContent=mode==='login'?'Log in':mode==='register'?'Create account':'Send reset link';switcher.textContent=mode==='login'?'Create account':'Back to login';}
        switcher.onclick=function(){mode=mode==='login'?'register':'login';paint();};forgot.onclick=function(){mode='forgot';paint();};
        resend.onclick=async function(){var address=(mode==='register'?email.value:username.value).trim();if(address.indexOf('@')<1){hmMsg(msg,'Enter your email address first.',true);return;}var r=await hmUal('resend_verify_email',{email:address});var text=r&&r.error?r.error:(r&&r.mail_sent===false?'Email could not be sent. Configure SMTP on the server and try again.':'If verification is pending, a new email has been sent.');hmMsg(msg,text,!!(r&&r.error)||(r&&r.mail_sent===false));};
        submit.onclick=async function(){
            hmMsg(msg,'',false);submit.disabled=true;var r;
            if(mode==='login'){r=await AttemptPasswordLogin(username.value.trim(),pass.value);if(r&&!r.error&&r.access_token){CRAC();return;}}
            else if(mode==='register'){if(pass.value.length<6||pass.value!==confirm.value){hmMsg(msg,'Passwords must match and contain at least 6 characters.',true);submit.disabled=false;return;}r=await hmUal('register_email',{email:email.value.trim(),password:pass.value,username:newName.value.trim()});}
            else r=await hmUal('request_password_reset',{email:email.value.trim()});
            submit.disabled=false;if(r&&r.error)hmMsg(msg,r.error,true);else if(mode==='register'&&r.mail_sent===false)hmMsg(msg,'Account created, but the verification email could not be sent. Configure SMTP on the server, then use Resend verification email.',true);else hmMsg(msg,mode==='register'?'Account created. Check your email to verify it before logging in.':'If the email is registered, a reset link has been sent.',false);
        };
        form.append(msg,username,email,newName,pass,confirm,submit,links);host.append(form);paint();
    }
    function hmRow(host,label,value){var row=OA(document.createElement('div'),{className:'hm-account-list-row'}),a=OA(document.createElement('span'),{}),b=OA(document.createElement('span'),{className:'hm-account-meta'});a.textContent=label;b.textContent=value;row.append(a,b);host.append(row);}
    async function RenderDevicesTab(host){
        host.textContent='Loading devices...';if(!await EnsureAccessToken()){host.textContent='Log in to manage devices.';return;}
        var r=await hmUal('list_devices',{did:GetOrCreateDeviceId()});host.innerHTML='';if(!r||r.error){host.textContent='Unable to load devices.';return;}
        (r.devices||[]).forEach(function(d){var row=OA(document.createElement('div'),{className:'hm-account-list-row'}),info=OA(document.createElement('div'),{}),name=OA(document.createElement('div'),{}),meta=OA(document.createElement('div'),{className:'hm-account-meta'});name.textContent=d.device_label||d.device_type||'Device';meta.textContent=(d.is_current?'This device · ':'')+(d.ip||'')+(d.last_active?' · '+new Date(d.last_active*1000).toLocaleString():'');info.append(name,meta);row.append(info);if(!d.is_current){var btn=OA(document.createElement('button'),{className:'btn btn-model-3',type:'button',innerHTML:'Sign out'});btn.onclick=async function(){btn.disabled=true;var x=await hmUal('revoke_device',{did:d.did});if(x&&!x.error)row.remove();else btn.disabled=false;};row.append(btn);}host.append(row);});
        if(!(r.devices||[]).length)host.textContent='No registered devices.';
    }
    async function RenderAccountTab(host){
        host.innerHTML='';
        if(!SN.user||!SN.user.loggedIn){var card=OA(document.createElement('section'),{className:'hm-account-card'});card.append(OA(document.createElement('h2'),{innerHTML:'Sign in to Scorika'}));RenderAuthForm(card);host.append(card);return;}
        var user=SN.user,profile=OA(document.createElement('section'),{className:'hm-account-card'}),title=OA(document.createElement('h2'),{});title.textContent=[user.first_name,user.last_name].filter(Boolean).join(' ')||user.name||'Account';profile.append(title);
        hmRow(profile,'Username',user.name||'—');hmRow(profile,'Email',user.email||'Not added');hmRow(profile,'Account ID',String(user.id||'—'));
        var actions=OA(document.createElement('div'),{className:'hm-account-actions'}),edit=OA(document.createElement('button'),{className:'btn btn-model-3',type:'button',innerHTML:'Edit profile'}),change=OA(document.createElement('button'),{className:'btn btn-model-3',type:'button',innerHTML:'Change password'}),logout=OA(document.createElement('button'),{className:'btn btn-model-3',type:'button',innerHTML:'Log out'});actions.append(edit,change,logout);profile.append(actions);host.append(profile);
        host.append(hmCreateFavoriteShortcuts('account'));
        var editBox=OA(document.createElement('section'),{className:'hm-account-card',style:'display:none'}),un=hmInput('text','Username',user.name),fn=hmInput('text','First name',user.first_name),ln=hmInput('text','Last name',user.last_name),em=hmInput('email','Email',user.email),emsg=OA(document.createElement('div'),{className:'hm-account-message'}),save=OA(document.createElement('button'),{className:'btn btn-model-1',type:'button',innerHTML:'Save changes'});
        editBox.append(OA(document.createElement('h3'),{innerHTML:'Edit profile'}),un,fn,ln,em,emsg,save);host.append(editBox);edit.onclick=function(){editBox.style.display=editBox.style.display==='none'?'':'none';};
        save.onclick=async function(){save.disabled=true;var r=await hmUal('update_profile',{username:un.value.trim(),first_name:fn.value.trim(),last_name:ln.value.trim(),email:em.value.trim()});save.disabled=false;if(!r||r.error){hmMsg(emsg,r&&r.error?r.error:'Update failed.',true);return;}user.name=r.user_name||un.value;user.first_name=r.first_name||fn.value;user.last_name=r.last_name||ln.value;user.email=r.email||user.email;PersistUserSession(user,SN.accessToken,localStorage.getItem('hm_rftk'));hmMsg(emsg,r.email_status==='verification_sent'?'Verification link sent to the new email.':'Profile updated.',false);};
        var passBox=OA(document.createElement('section'),{className:'hm-account-card',style:'display:none'}),old=hmInput('password','Current password',''),next=hmInput('password','New password',''),again=hmInput('password','Confirm new password',''),pmsg=OA(document.createElement('div'),{className:'hm-account-message'}),savePass=OA(document.createElement('button'),{className:'btn btn-model-1',type:'button',innerHTML:'Update password'});passBox.append(OA(document.createElement('h3'),{innerHTML:'Change password'}),old,next,again,pmsg,savePass);host.append(passBox);change.onclick=function(){passBox.style.display=passBox.style.display==='none'?'':'none';};
        savePass.onclick=async function(){if(next.value.length<6||next.value!==again.value){hmMsg(pmsg,'Passwords must match and contain at least 6 characters.',true);return;}savePass.disabled=true;var r=await hmUal('change_password',{old_password:old.value,new_password:next.value});savePass.disabled=false;hmMsg(pmsg,r&&r.error?r.error:'Password updated.',!!(r&&r.error));};
        logout.onclick=async function(){logout.disabled=true;await LogoutUser();RenderAccountTab(host);};
        var devices=OA(document.createElement('section'),{className:'hm-account-card'}),devList=OA(document.createElement('div'),{className:'hm-account-list'});devices.append(OA(document.createElement('h3'),{innerHTML:'Devices'}),devList);host.append(devices);RenderDevicesTab(devList);
        RenderHistoryTab(host);
    }
    function hmRenderUserItemList(container,type,ids){
        if(!Array.isArray(ids)||!ids.length){
            var empty=OA(document.createElement('div'),{className:'hm-account-meta'});empty.textContent='No '+type+' items yet.';container.append(empty);return;
        }
        ids.slice(0,20).forEach(function(id){
            var row=OA(document.createElement('div'),{className:'hm-account-list-row'});
            var link=OA(document.createElement('a'),{href:'/'+type+'/'+id});
            var group=SN[type]||{},item=group[id]||null;
            var label=item?(item.name||item.title||item[type+'_name']||''):'';
            if(!label&&item&&typeof entityName==='function')label=entityName(item,'fa')||entityName(item,'en');
            link.textContent=label||type.charAt(0).toUpperCase()+type.slice(1)+' #'+id;
            row.append(link);container.append(row);
        });
        if(ids.length>20){var more=OA(document.createElement('div'),{className:'hm-account-meta'});more.textContent='Showing 20 of '+ids.length;container.append(more);}
    }
    function hmFavoriteShortcutItems(){
        return [
            {type:'song',label:'Songs',icon:svg_songs},
            {type:'book',label:'Books',icon:svg_books},
            {type:'author',label:'Authors',icon:'<svg viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg"><path d="M7 7c0 2.2 1.8 4 4 4s4-1.8 4-4-1.8-4-4-4-4 1.8-4 4" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"/><path d="M5 21v-2c0-2.2 1.8-4 4-4h3" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"/><path d="M14.8 18.5c0 1.4 1.2 2.6 2.6 2.6s2.6-1.2 2.6-2.6-1.2-2.6-2.6-2.6-2.6 1.2-2.6 2.6M20 18.5V12" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"/></svg>'}
        ];
    }
    function hmOpenFavoriteShortcut(type){
        if(['song','book','author'].indexOf(type)<0)return;
        chp('/favorites/'+type);
    }
    function hmCreateFavoriteShortcuts(context){
        var section=OA(document.createElement('section'),{className:'hm-favorite-shortcuts hm-favorite-shortcuts-'+context});
        var grid=OA(document.createElement('div'),{className:'hm-favorite-shortcuts-grid'});
        section.append(grid);
        hmFavoriteShortcutItems().forEach(function(item){
            var count=(SN.profile.favorite&&SN.profile.favorite[item.type]||[]).length;
            var button=OA(document.createElement('button'),{className:'hm-favorite-shortcut hm-favorite-shortcut-'+item.type,type:'button'});
            var icon=OA(document.createElement('span'),{className:'hm-favorite-shortcut-icon',innerHTML:item.icon});
            var label=OA(document.createElement('span'),{className:'hm-favorite-shortcut-label',textContent:item.label});
            var total=OA(document.createElement('span'),{className:'hm-favorite-shortcut-count',textContent:String(count)});
            button.append(icon,label,total);
            button.setAttribute('aria-label',item.label+' bookmarks, '+count+' items');
            button.addEventListener('click',function(){hmOpenFavoriteShortcut(item.type);});
            grid.append(button);
        });
        return section;
    }
    async function CRFavoriteLanding(type){
        if(['song','book','author'].indexOf(type)<0){CRNF();return;}
        var labels={song:'Songs',book:'Books',author:'Authors'};
        var root=OA(document.createElement('div'),{className:'content favorite-landing-page'});
        var menu=OA(document.createElement('div'),{className:'left-menu favorite-landing-menu'});
        var back=OA(document.createElement('button'),{className:'arrow-btn',type:'button',innerHTML:svg_arl,title:'Back','aria-label':'Back'});
        back.onclick=function(){chp('/account');};
        var menuBtn=OA(document.createElement('button'),{className:'arrow-btn favorite-landing-menu-btn',id:'MenuBtn',type:'button',innerHTML:'☰',title:'Menu','aria-label':'Menu'});
        menuBtn.setAttribute('data-target','toastMenu');
        var refresh=OA(document.createElement('button'),{className:'arrow-btn favorite-landing-action',type:'button',textContent:'↻',title:'Refresh','aria-label':'Refresh'});
        var layout=OA(document.createElement('button'),{className:'arrow-btn favorite-landing-action',type:'button',textContent:'▦',title:'Switch layout','aria-label':'Switch layout'});
        var menuRefresh=OA(document.createElement('button'),{className:'arrow-btn favorite-landing-menu-action',type:'button',textContent:'↻',title:'Refresh','aria-label':'Refresh'});
        var menuLayout=OA(document.createElement('button'),{className:'arrow-btn favorite-landing-menu-action',type:'button',textContent:'▦',title:'Switch layout','aria-label':'Switch layout'});
        var aru=OA(document.createElement('button'),{className:'arrow-btn favorite-landing-arrow',type:'button',innerHTML:svg_aru,title:'Scroll up','aria-label':'Scroll up'});
        var ard=OA(document.createElement('button'),{className:'arrow-btn favorite-landing-arrow',type:'button',innerHTML:svg_ard,title:'Scroll down','aria-label':'Scroll down'});
        var fsc=OA(document.createElement('button'),{className:'arrow-btn favorite-landing-fullscreen',id:'fsBtn',type:'button',innerHTML:svg_full,title:'Fullscreen','aria-label':'Fullscreen'});
        aru.onclick=function(){grid.scrollBy({top:-Math.max(240,grid.clientHeight*.75),behavior:'smooth'});};
        ard.onclick=function(){grid.scrollBy({top:Math.max(240,grid.clientHeight*.75),behavior:'smooth'});};
        fsc.onclick=toggleScorikaFullscreen;syncFullscreenControls();
        var body=OA(document.createElement('div'),{className:'rigth-content favorite-landing-content'});
        var panel=OA(document.createElement('div'),{className:'left-box favorite-landing-box'});
        var toolbar=OA(document.createElement('div'),{className:'score-container favorite-landing-toolbar'});
        var title=OA(document.createElement('div'),{className:'title'});
        var actions=OA(document.createElement('div'),{className:'favorite-landing-actions'});
        actions.append(refresh,layout);
        title.append(OA(document.createElement('div'),{className:'text1',textContent:labels[type]}));
        toolbar.append(title,actions);
        menu.append(back,menuBtn,menuRefresh,menuLayout,aru,ard,fsc);
        var grid=OA(document.createElement('div'),{className:'item-container favorite-landing-grid is-grid'});
        var grid=OA(document.createElement('div'),{className:'item-container favorite-landing-grid is-grid'});
        var empty=OA(document.createElement('div'),{className:'favorite-landing-empty',textContent:'No '+labels[type].toLowerCase()+' bookmarked yet.'});
        panel.append(toolbar,grid,empty);body.append(panel);root.append(menu,body);
        var toastMenuLayer=OA(document.createElement('div'),{className:'toast-layer',id:'toastMenu'});
        if(PMenu)AC(toastMenuLayer,PMenu);
        root.append(toastMenuLayer);AC(MCTR,root);
        ToastManager();
        var topBack=document.getElementById('topBarBack');
        if(topBack)topBack.onclick=function(){chp('/account');};
        var isGrid=true,items=[];
        function draw(){
            grid.innerHTML='';
            if(type==='song')renderSongList(items,grid);
            else if(type==='book')renderBookList(items,grid);
            else renderAuthorList(items,grid);
            grid.classList.toggle('is-grid',isGrid);grid.classList.toggle('is-list',!isGrid);
            grid.style.display=items.length?'':'none';empty.style.display=items.length?'none':'';
            [layout,menuLayout].forEach(function(button){
                button.textContent=isGrid?'☷':'▦';
                button.setAttribute('aria-label',isGrid?'Switch to list view':'Switch to grid view');
            });
            lazyLoad();
        }
        async function load(sync){
            refresh.disabled=true;grid.setAttribute('aria-busy','true');
            try{
                if(sync)await ManualSyncFavorites();
                var ids=(SN.profile.favorite&&SN.profile.favorite[type]||[]).slice();
                var table=SN[type]||{};
                await Promise.all(ids.map(function(id){return table[id]?Promise.resolve():gjs([type,id]).catch(function(){return null;});}));
                items=ids.map(function(id){return (SN[type]||{})[id];}).filter(Boolean);
                if(type==='song')items=sortSongsByName(items);
                draw();
            }finally{refresh.disabled=false;grid.removeAttribute('aria-busy');}
        }
        [refresh,menuRefresh].forEach(function(button){button.onclick=function(){load(true);};});
        [layout,menuLayout].forEach(function(button){button.onclick=function(){isGrid=!isGrid;draw();};});
        await load(false);
    }
    async function RenderHistoryTab(host){
        var card=OA(document.createElement('section'),{className:'hm-account-card'}),list=OA(document.createElement('div'),{className:'hm-account-list'}),btn=OA(document.createElement('button'),{className:'btn btn-model-3',type:'button',innerHTML:'Sync history'});
        card.append(OA(document.createElement('h3'),{innerHTML:'Playback history'}));
        hmRenderUserItemList(list,'song',(SN.profile.history||[]).map(function(x){return x.id;}));
        card.append(list,btn);host.append(card);
        btn.onclick=async function(){btn.disabled=true;var ok=await ManualSyncHistory();btn.disabled=false;btn.textContent=ok?'Synced':'Try again';};
    }
    function CRVerifyEmail(token){var root=OA(document.createElement('div'),{className:'content hm-account-shell'}),card=OA(document.createElement('section'),{className:'hm-account-card'}),msg=OA(document.createElement('div'),{className:'hm-account-message'});card.append(OA(document.createElement('h2'),{innerHTML:'Email verification'}),msg);root.append(card);AC(MCTR,root);hmUal('verify_email',{token:token}).then(async function(r){if(r&&r.error==='invalid_token')r=await hmUal('confirm_email_token',{token:token});hmMsg(msg,r&&r.error?r.error:'Email confirmed. You can now sign in.',!!(r&&r.error));});}
    function CRLinkEmail(token){var root=OA(document.createElement('div'),{className:'content hm-account-shell'}),card=OA(document.createElement('section'),{className:'hm-account-card'}),msg=OA(document.createElement('div'),{className:'hm-account-message'});card.append(OA(document.createElement('h2'),{innerHTML:'Link accounts'}),msg);root.append(card);AC(MCTR,root);hmUal('confirm_email_token',{token:token}).then(function(r){hmMsg(msg,r&&r.error?r.error:'Accounts linked. Sign in with the email account.',!!(r&&r.error));});}
    function CRReset(token){var root=OA(document.createElement('div'),{className:'content hm-account-shell'}),card=OA(document.createElement('section'),{className:'hm-account-card'}),p=hmInput('password','New password',''),p2=hmInput('password','Confirm new password',''),msg=OA(document.createElement('div'),{className:'hm-account-message'}),btn=OA(document.createElement('button'),{className:'btn btn-model-1',type:'button',innerHTML:'Set password'});card.append(OA(document.createElement('h2'),{innerHTML:'Reset password'}),p,p2,msg,btn);root.append(card);AC(MCTR,root);btn.onclick=async function(){if(p.value.length<6||p.value!==p2.value){hmMsg(msg,'Passwords must match and contain at least 6 characters.',true);return;}btn.disabled=true;var r=await hmUal('reset_password',{token:token,password:p.value});btn.disabled=false;hmMsg(msg,r&&r.error?r.error:'Password reset. You can now sign in.',!!(r&&r.error));};}


    // Load the canonical instrument catalog from the database.
    SN.instrument = SN.instrument || [];
    SN.instrumentById = SN.instrumentById || {};
    SN.instrumentBySlug = SN.instrumentBySlug || {};
    SN.instrumentByProgram = SN.instrumentByProgram || {};
    SN.instrumentReady = false;
    SN.instrumentLoading = false;
    SN.instrumentCallbacks = SN.instrumentCallbacks || [];

    SN.loadInstruments = function (done) {
        if (SN.instrumentReady) {
            if (typeof done === 'function') done(null, SN.instrument);
            return;
        }
        if (typeof done === 'function') SN.instrumentCallbacks.push(done);
        if (SN.instrumentLoading) return;

        SN.instrumentLoading = true;
        getJSON('/?_qjs=ins', function (err, response) {
            var items = response && Array.isArray(response.ins) ? response.ins : null;
            if (!err && items) {
                var byId = {}, bySlug = {}, byProgram = {};
                for (var i = 0; i < items.length; i++) {
                    var item = items[i];
                    if (!item || item.id == null || !item.slug) continue;
                    item.id = Number(item.id);
                    byId[String(item.id)] = item;
                    bySlug[String(item.slug)] = item;
                    var program = item.data && item.data.program;
                    if (item.data && item.data.type === 'melodic' &&
                        program && program.display_number != null) {
                        byProgram[String(Number(program.display_number))] = item;
                    }
                }
                SN.instrument = items;
                SN.instrumentById = byId;
                SN.instrumentBySlug = bySlug;
                SN.instrumentByProgram = byProgram;
                SN.instrumentReady = true;
            } else {
                err = err || new Error('Invalid instrument response');
                console.error('Unable to load Scorika instruments', err);
            }

            SN.instrumentLoading = false;
            var callbacks = SN.instrumentCallbacks.splice(0);
            callbacks.forEach(function (callback) {
                try { callback(err || null, SN.instrumentReady ? SN.instrument : []); }
                catch (callbackError) { console.error(callbackError); }
            });
        });
    };

    SN.loadInstruments();

    
    var e,a={},l={};
    var MCLN = $(".ln");
    var MCTR = $(".main-container");
    var MCNT;
    var PIANO = $("#Piano");
    var CPIANO = $("#Cpiano");
    // Detached parking host keeps the single CPiano instance alive while hidden on song pages.
    var cpianoParking = document.createElement("div");
    cpianoParking.id = "cpiano-parking";

    function moveCPianoTo(host) {
        if (CPIANO && host && CPIANO.parentNode !== host) {
            host.appendChild(CPIANO);
        }
    }

    var PMenu = null;
    var settingsMount = document.querySelector("#topBarSettingsPanel .top-bar-settings-content");
    var TSetting = document.createElement("div");
    TSetting.id = "TSetting";
    if (settingsMount) settingsMount.appendChild(TSetting);

    /*
     * Settings sections are rendered here rather than embedded in page HTML.
     * Page-specific visibility is controlled by ScorikaSettingsConfig.
     */
    window.ScorikaSettingsConfig = {
        song: ["player", "display", "piano-roll", "audio"],
        home: ["language"]
    };

    function renderScorikaSettings() {
        if (!TSetting || TSetting.getAttribute("data-rendered") === "true") return;
        TSetting.innerHTML =
            '<button class="arrow-btn synth-settings-close" type="button" aria-label="Close settings">✕</button>' +
            '<div class="synth-settings-grid">' +
                '<section class="synth-settings-group synth-settings-language" data-setting-section="language" aria-label="Language">' +
                    '<h6>Language</h6>' +
                    '<div class="top-bar-language-options">' +
                        '<button class="top-bar-language-option" type="button" data-language="fa" aria-label="Persian" aria-pressed="false"><span class="top-bar-language-flag" aria-hidden="true">🇮🇷</span><span>فارسی</span></button>' +
                        '<button class="top-bar-language-option" type="button" data-language="en" aria-label="English" aria-pressed="false"><span class="top-bar-language-flag" aria-hidden="true">🇬🇧</span><span>English</span></button>' +
                    '</div>' +
                '</section>' +
                '<section class="synth-settings-group synth-settings-actions" data-setting-section="player" aria-label="Player actions">' +
                    '<h6>Player</h6>' +
                    '<div class="synth-settings-action-grid">' +
                        '<button class="instrument-btn icon-btn" id="synthInstrumentSettingsBtn" type="button"><div class="icon-btn-image">🎷</div><span class="icon-btn-label">Instruments</span></button>' +
                        '<button class="instrument-btn icon-btn loopBtn" type="button"><div class="icon-btn-image"><span>🔁</span></div><span class="icon-btn-label">Loop</span></button>' +
                        '<button class="instrument-btn icon-btn barToggleBtn" type="button"><div class="icon-btn-image"><span>📊</span></div><span class="icon-btn-label">Bar Marker</span></button>' +
                        '<button class="instrument-btn icon-btn" id="synthSustainBtn" type="button" aria-label="Sustain pedal" aria-pressed="false"><div class="icon-btn-image">🎶</div><span class="icon-btn-label">Sustain</span><span class="sustain-state">OFF</span></button>' +
                        '<button class="instrument-btn icon-btn" id="refreshBtn" type="button"><div class="icon-btn-image">↻</div><span class="icon-btn-label">Reload</span></button>' +
                    '</div>' +
                    '<input id="loopCount" type="number" value="0" style="display:none;">' +
                '</section>' +
                '<section class="synth-settings-group synth-settings-switches" data-setting-section="display" aria-label="Display switches">' +
                    '<h6>Display</h6>' +
                    '<label class="setting-item piano-color-setting" for="pianoNoteColorsToggle"><span>Color piano keys</span><input type="checkbox" id="pianoNoteColorsToggle" role="switch" aria-label="Color piano keys" aria-checked="false"><span class="piano-color-switch" aria-hidden="true"></span></label>' +
                    '<label class="setting-item piano-color-setting" for="pianoActiveColorsToggle"><span>Color active keys</span><input type="checkbox" id="pianoActiveColorsToggle" role="switch" aria-label="Color active keys" aria-checked="false"><span class="piano-color-switch" aria-hidden="true"></span></label>' +
                    '<label class="setting-item piano-color-setting" for="pianoVisibilityToggle"><span>Show piano</span><input type="checkbox" id="pianoVisibilityToggle" role="switch" aria-label="Show piano" aria-checked="true" checked><span class="piano-color-switch" aria-hidden="true"></span></label>' +
                    '<label class="setting-item piano-color-setting" for="cpianoVisibilityToggle"><span>Show CPiano</span><input type="checkbox" id="cpianoVisibilityToggle" role="switch" aria-label="Show CPiano" aria-checked="false"><span class="piano-color-switch" aria-hidden="true"></span></label>' +
                '</section>' +
                '<section class="synth-settings-group synth-settings-piano-roll" data-setting-section="piano-roll" aria-label="Piano Roll octave range">' +
                    '<h6>Piano Roll</h6>' +
                    '<div class="piano-octave-controls" role="group" aria-label="Visible piano octave range">' +
                        '<button type="button" class="piano-octave-btn" id="pianoOctaveStartDown" title="Show a lower starting octave" aria-label="Show a lower starting octave">+</button>' +
                        '<button type="button" class="piano-octave-btn" id="pianoOctaveStartUp" title="Move the starting octave higher" aria-label="Move the starting octave higher">−</button>' +
                        '<output class="piano-octave-count" id="pianoOctaveCount" aria-live="polite">9</output>' +
                        '<button type="button" class="piano-octave-btn" id="pianoOctaveEndDown" title="Move the ending octave lower" aria-label="Move the ending octave lower">−</button>' +
                        '<button type="button" class="piano-octave-btn" id="pianoOctaveEndUp" title="Show a higher ending octave" aria-label="Show a higher ending octave">+</button>' +
                    '</div>' +
                    '<div class="piano-octave-hint">Adjust the visible range from either end.</div>' +
                '</section>' +
                '<section class="synth-settings-group synth-settings-audio" data-setting-section="audio" aria-label="Audio controls">' +
                    '<h6>Audio</h6>' +
                    '<div class="synth-settings-range"><label for="loopstart-control">Master volume</label><div><input id="loopstart-control" type="range" min="0" max="40" step="1" value="0"><span id="loopstart-value">0</span></div></div>' +
                    '<div class="synth-settings-range"><label for="Tempo-control">Tempo</label><div><input id="Tempo-control" type="range" min="10" max="320" step="1" value="120"><span id="Tempo-value">0</span></div></div>' +
                '</section>' +
            '</div>';
        TSetting.classList.add("synth-settings-panel");
        TSetting.setAttribute("data-rendered", "true");
    }

    function applyScorikaSettingsPage(pageName) {
        if (!TSetting) return;
        renderScorikaSettings();
        var visibleSections = window.ScorikaSettingsConfig[pageName] || [];
        TSetting.querySelectorAll("[data-setting-section]").forEach(function(section) {
            section.hidden = visibleSections.indexOf(section.getAttribute("data-setting-section")) === -1;
        });
        var closeButton = TSetting.querySelector(".synth-settings-close");
        if (closeButton) closeButton.style.display = "";
        TSetting.setAttribute("data-settings-page", pageName);
    }

    // Public page-level configuration hook: sections can be changed without
    // rebuilding the settings markup or changing the controls' existing IDs.
    window.ScorikaSetSettingsSections = function(pageName, sectionNames) {
        if (!pageName || !Array.isArray(sectionNames)) return false;
        window.ScorikaSettingsConfig[pageName] = sectionNames.slice();
        if (TSetting && TSetting.getAttribute("data-settings-page") === pageName) {
            applyScorikaSettingsPage(pageName);
        }
        return true;
    };

    renderScorikaSettings();

    // Instrument catalog panel is an independent JS-rendered view.
    var InsList = document.createElement("section");
    InsList.id = "ins-list";
    InsList.className = "instrument-settings-panel";
    var instrumentCatalog = document.createElement("div");
    instrumentCatalog.id = "instrument-catalog-list";
    InsList.appendChild(instrumentCatalog);

    var InsListMount = document.querySelector("#topBarSettingsPanel .top-bar-settings-content");
    if (InsListMount) InsListMount.appendChild(InsList);
    InsList.style.display = "none";
    var InsNav = $("#ins-bar-nav");
    var SlidOct = $("#slider-oct");
    var HP = "https://scorika.ir/";
    var CDN = "https://cdn.hamrahang.ir";
    var CDNMP3 = "https://cdn.hamrahang.ir/mp3/"; 
    var HB = "/book/";
    var HS = "/song/";
    var HA = "/author/";
    var HT = "/image/";
    var HSU = "https://hamrahang.ir/song/";
    var HPL = "/playlist/";
    var HPLU = "https://hamrahang.ir/playlist/";
    var aaa = ["New Tracks"];
    var Logo = '/image/scorika_logo.svg';
    var svg_bok = '<svg fill="currentColor" viewBox="0 0 32 32" xmlns="http://www.w3.org/2000/svg"><g id="SVGRepo_bgCarrier" stroke-width="0"></g><g id="SVGRepo_tracerCarrier" stroke-linecap="round" stroke-linejoin="round"></g><g id="SVGRepo_iconCarrier"> <title>books</title> <path d="M30.639 26.361l-6.211-23.183c-0.384-1.398-1.644-2.408-3.139-2.408-0.299 0-0.589 0.040-0.864 0.116l0.023-0.005-2.896 0.776c-0.23 0.065-0.429 0.145-0.618 0.243l0.018-0.008c-0.594-0.698-1.472-1.14-2.453-1.143h-2.999c-0.76 0.003-1.457 0.27-2.006 0.713l0.006-0.005c-0.543-0.438-1.24-0.705-1.999-0.708h-3.001c-1.794 0.002-3.248 1.456-3.25 3.25v24c0.002 1.794 1.456 3.248 3.25 3.25h3c0.76-0.003 1.457-0.269 2.006-0.712l-0.006 0.005c0.543 0.438 1.24 0.704 1.999 0.708h2.999c1.794-0.002 3.248-1.456 3.25-3.25v-13.053l3.717 13.873c0.382 1.398 1.641 2.408 3.136 2.408 0.3 0 0.59-0.041 0.866-0.117l-0.023 0.005 2.898-0.775c1.398-0.386 2.407-1.646 2.407-3.141 0-0.298-0.040-0.587-0.115-0.862l0.005 0.023zM19.026 10.061l4.346-1.165 3.494 13.042-4.345 1.164zM18.199 4.072l2.895-0.775c0.056-0.015 0.121-0.023 0.188-0.023 0.346 0 0.639 0.231 0.731 0.547l0.001 0.005 0.712 2.656-4.346 1.165-0.632-2.357v-0.848c0.094-0.179 0.254-0.312 0.446-0.37l0.005-0.001zM11.5 3.25h2.998c0.412 0.006 0.744 0.338 0.75 0.749v2.75l-4.498 0.001v-2.75c0.006-0.412 0.338-0.744 0.749-0.75h0.001zM8.25 22.75h-4.5v-13.5l4.5-0.001zM10.75 9.25l4.498-0.001v13.501h-4.498zM4.5 3.25h3c0.412 0.006 0.744 0.338 0.75 0.749v2.75l-4.5 0.001v-2.75c0.006-0.412 0.338-0.744 0.749-0.75h0.001zM7.5 28.75h-3c-0.412-0.006-0.744-0.338-0.75-0.749v-2.751h4.5v2.75c-0.006 0.412-0.338 0.744-0.749 0.75h-0.001zM14.498 28.75h-2.998c-0.412-0.006-0.744-0.338-0.75-0.749v-2.751h4.498v2.75c-0.006 0.412-0.338 0.744-0.749 0.75h-0.001zM27.693 27.928l-2.896 0.775c-0.057 0.015-0.122 0.024-0.189 0.024-0.139 0-0.269-0.037-0.381-0.102l0.004 0.002c-0.171-0.099-0.298-0.259-0.35-0.45l-0.001-0.005-0.711-2.655 4.345-1.164 0.712 2.657c0.015 0.056 0.023 0.12 0.023 0.186 0 0.347-0.232 0.639-0.549 0.73l-0.005 0.001z"></path> </g></svg>';
    var svg_sng = '<svg fill="currentColor" xmlns="http://www.w3.org/2000/svg" xmlns:xlink="http://www.w3.org/1999/xlink" viewBox="0 0 512 512" xml:space="preserve"><g id="SVGRepo_bgCarrier" stroke-width="0"></g><g id="SVGRepo_tracerCarrier" stroke-linecap="round" stroke-linejoin="round"></g><g id="SVGRepo_iconCarrier"> <g> <path class="st0" d="M443.643,0v326.061c0,23.864-26.356-3.965-78.048,1.992c-66.323,8.226-113.17,60.232-112.999,109.071 c0.17,48.874,54.068,81.851,120.338,73.616c78.156-3.75,128.035-54.562,127.855-103.445V0H443.643z"></path> <rect x="11.211" y="6.109" class="st0" width="347.942" height="59.254"></rect> <rect x="11.211" y="132.826" class="st0" width="347.942" height="59.253"></rect> <path class="st0" d="M11.211,386.257v59.246h187.8c-0.342-3.32-0.566-6.684-0.574-10.101c-0.054-17.019,3.57-33.607,10.19-49.144 H11.211z"></path> <path class="st0" d="M342.809,290.698c5.589-0.637,10.998-0.951,16.345-1.05v-30.106H11.211v59.244h255.136 C288.381,304.234,314.505,294.205,342.809,290.698z"></path> </g> </g></svg>';
    var svg_aru = '<svg width="800px" height="800px" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg"><path d="M12 8L12 16" stroke="#323232" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/><path d="M15 11L12.087 8.08704V8.08704C12.039 8.03897 11.961 8.03897 11.913 8.08704V8.08704L9 11" stroke="#323232" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/></svg>';
    var svg_ard = '<svg width="800px" height="800px" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg"><path d="M12 16L12 8" stroke="#323232" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/><path d="M9 13L11.913 15.913V15.913C11.961 15.961 12.039 15.961 12.087 15.913V15.913L15 13" stroke="#323232" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/></svg>';
    var svg_arl = '<svg width="800px" height="800px" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg"><path d="M8 12L16 12" stroke="#323232" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/><path d="M11 9L8.08704 11.913V11.913C8.03897 11.961 8.03897 12.039 8.08704 12.087V12.087L11 15" stroke="#323232" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/></svg>';
    var svg_arr = '<svg width="800px" height="800px" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg"><path d="M16 12L8 12" stroke="#323232" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/><path d="M13 15L15.913 12.087V12.087C15.961 12.039 15.961 11.961 15.913 11.913V11.913L13 9" stroke="#323232" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/></svg>';
    var svg_src = '<svg width="800px" height="800px" viewBox="0 0 16 16" fill="none" xmlns="http://www.w3.org/2000/svg"><path fill="#fff" fill-rule="evenodd" d="M9.33095244,9.33095244 C10.5370132,8.12489168 10.5370132,6.16948083 9.33095244,4.96342007 C8.12489168,3.75735931 6.16948083,3.75735931 4.96342007,4.96342007 C3.75735931,6.16948083 3.75735931,8.12489168 4.96342007,9.33095244 C6.16948083,10.5370132 8.12489168,10.5370132 9.33095244,9.33095244 Z M9.98606911,11.4419132 C7.98755133,12.7659816 5.26838878,12.5476094 3.50757595,10.7867966 C1.49747468,8.7766953 1.49747468,5.51767722 3.50757595,3.50757595 C5.51767722,1.49747468 8.7766953,1.49747468 10.7867966,3.50757595 C12.5476094,5.26838878 12.7659816,7.98755133 11.4419132,9.98606911 L13.6984848,12.2426407 C14.1005051,12.6446609 14.1005051,13.2964646 13.6984848,13.6984848 C13.2964646,14.1005051 12.6446609,14.1005051 12.2426407,13.6984848 L9.98606911,11.4419132 L9.98606911,11.4419132 Z"/></svg>';

    var svg_home = "<svg height=\"200px\" width=\"200px\" xmlns=\"http://www.w3.org/2000/svg\" xmlns:xlink=\"http://www.w3.org/1999/xlink\" viewBox=\"0 0 512 512\" xml:space=\"preserve\" fill=\"currentColor\"><g id=\"SVGRepo_bgCarrier\" stroke-width=\"0\"></g><g id=\"SVGRepo_tracerCarrier\" stroke-linecap=\"round\" stroke-linejoin=\"round\"></g><g id=\"SVGRepo_iconCarrier\"> <g> <polygon class=\"st0\" points=\"434.162,293.382 434.162,493.862 308.321,493.862 308.321,368.583 203.682,368.583 203.682,493.862 77.841,493.862 77.841,293.382 256.002,153.862 \"></polygon> <polygon class=\"st0\" points=\"0,242.682 256,38.93 512,242.682 482.21,285.764 256,105.722 29.79,285.764 \"></polygon> <polygon class=\"st0\" points=\"439.853,18.138 439.853,148.538 376.573,98.138 376.573,18.138 \"></polygon> </g> </g></svg>";
    var svg_search = '<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 36 36"><path fill="#9AAAB4" d="M27.388 24.642L24.56 27.47l-4.95-4.95 2.828-2.828z"/><path fill="#66757F" d="M34.683 29.11l-5.879-5.879c-.781-.781-2.047-.781-2.828 0l-2.828 2.828c-.781.781-.781 2.047 0 2.828l5.879 5.879c1.562 1.563 4.096 1.563 5.658 0 1.56-1.561 1.559-4.094-.002-5.656z"/><circle fill="#8899A6" cx="13.586" cy="13.669" r="13.5"/><circle fill="#BBDDF5" cx="13.586" cy="13.669" r="9.5"/></svg>';
	var svg_search_menu = "<svg fill=\"currentColor\" width=\"800px\" height=\"800px\" viewBox=\"0 0 16 16\" xmlns=\"http://www.w3.org/2000/svg\"><path d=\"M9.33095244,9.33095244 C10.5370132,8.12489168 10.5370132,6.16948083 9.33095244,4.96342007 C8.12489168,3.75735931 6.16948083,3.75735931 4.96342007,4.96342007 C3.75735931,6.16948083 3.75735931,8.12489168 4.96342007,9.33095244 C6.16948083,10.5370132 8.12489168,10.5370132 9.33095244,9.33095244 Z M9.98606911,11.4419132 C7.98755133,12.7659816 5.26838878,12.5476094 3.50757595,10.7867966 C1.49747468,8.7766953 1.49747468,5.51767722 3.50757595,3.50757595 C5.51767722,1.49747468 8.7766953,1.49747468 10.7867966,3.50757595 C12.5476094,5.26838878 12.7659816,7.98755133 11.4419132,9.98606911 L13.6984848,12.2426407 C14.1005051,12.6446609 14.1005051,13.2964646 13.6984848,13.6984848 C13.2964646,14.1005051 12.6446609,14.1005051 12.2426407,13.6984848 L9.98606911,11.4419132 L9.98606911,11.4419132 Z\"/></svg>";
    var svg_instrument = "<svg fill=\"currentColor\" xmlns=\"http://www.w3.org/2000/svg\" xmlns:xlink=\"http://www.w3.org/1999/xlink\" viewBox=\"0 0 511.996 511.996\" xml:space=\"preserve\"><g id=\"SVGRepo_bgCarrier\" stroke-width=\"0\"></g><g id=\"SVGRepo_tracerCarrier\" stroke-linecap=\"round\" stroke-linejoin=\"round\"></g><g id=\"SVGRepo_iconCarrier\"> <g> <g> <path d=\"M394.765,78.51H117.232C52.591,78.51,0,131.101,0,195.744v223.981c0,7.6,6.161,13.761,13.761,13.761H62.66h64.402h0.264 h64.138h0.264h64.138h0.264h64.138h0.264h64.138h0.264h64.402h48.9c7.599,0,13.761-6.161,13.761-13.761V195.744 C512,131.101,459.409,78.51,394.765,78.51z M113.301,405.963H76.42V301.091h36.88V405.963z M177.704,405.963h-36.616V301.091 h36.616V405.963z M242.106,405.963H205.49V301.091h36.616V405.963z M306.509,405.963h-36.616V301.091h36.616V405.963z M370.911,405.963h-36.616V301.091h36.616V405.963z M435.578,405.963h-36.88V301.091h36.88V405.963z M463.1,405.963V287.33 c0-7.6-6.162-13.761-13.761-13.761h-64.402h-0.264h-64.138h-0.264h-64.138h-0.264h-64.138h-0.264h-64.14h-0.264H62.66 c-7.6,0-13.761,6.161-13.761,13.761v118.633H27.522V195.744c0-49.467,40.245-89.711,89.711-89.711h277.533 c49.467,0,89.712,40.245,89.712,89.711v210.219H463.1z\"></path> </g> </g> <g> <g> <path d=\"M274.141,153.85h-77.564c-7.6,0-13.761,6.161-13.761,13.761c0,7.6,6.161,13.761,13.761,13.761h77.564 c7.599,0,13.761-6.161,13.761-13.761C287.902,160.011,281.74,153.85,274.141,153.85z\"></path> </g> </g> <g> <g> <path d=\"M328.905,164.929c-0.165-0.881-0.439-1.748-0.771-2.573c-0.344-0.839-0.772-1.638-1.266-2.381 c-0.509-0.757-1.087-1.459-1.72-2.092s-1.335-1.211-2.093-1.706c-0.743-0.495-1.541-0.922-2.367-1.266 c-0.839-0.344-1.706-0.619-2.573-0.784c-1.775-0.358-3.605-0.358-5.38,0c-0.881,0.165-1.748,0.44-2.573,0.784 c-0.838,0.344-1.636,0.771-2.379,1.266c-0.757,0.495-1.46,1.073-2.093,1.706s-1.211,1.335-1.705,2.092 c-0.495,0.743-0.922,1.541-1.266,2.381c-0.344,0.826-0.605,1.693-0.784,2.573c-0.179,0.881-0.275,1.789-0.275,2.683 c0,0.894,0.096,1.803,0.275,2.683c0.177,0.881,0.44,1.748,0.784,2.573c0.344,0.839,0.771,1.638,1.266,2.381 c0.494,0.757,1.072,1.459,1.705,2.092c0.633,0.633,1.336,1.211,2.093,1.706c0.743,0.495,1.541,0.922,2.379,1.266 c0.827,0.344,1.693,0.605,2.573,0.784c0.882,0.179,1.79,0.275,2.683,0.275c0.894,0,1.804-0.096,2.697-0.275 c0.867-0.179,1.734-0.44,2.573-0.784c0.826-0.344,1.624-0.771,2.367-1.266c0.758-0.495,1.46-1.073,2.093-1.706 c0.633-0.633,1.211-1.335,1.72-2.092c0.494-0.743,0.922-1.541,1.266-2.381c0.33-0.826,0.604-1.693,0.771-2.573 c0.179-0.881,0.275-1.789,0.275-2.683C329.18,166.718,329.083,165.81,328.905,164.929z\"></path> </g> </g> <g> <g> <path d=\"M315.422,208.893h-77.564c-7.6,0-13.761,6.161-13.761,13.761c0,7.6,6.161,13.761,13.761,13.761h77.564 c7.599,0,13.761-6.161,13.761-13.761C329.183,215.054,323.022,208.893,315.422,208.893z\"></path> </g> </g> <g> <g> <path d=\"M210.065,219.972c-0.179-0.881-0.44-1.748-0.784-2.587c-0.344-0.826-0.771-1.624-1.266-2.367 c-0.495-0.757-1.073-1.459-1.706-2.092s-1.335-1.211-2.092-1.706c-0.743-0.495-1.555-0.922-2.381-1.266 c-0.826-0.344-1.693-0.619-2.573-0.784c-1.775-0.358-3.605-0.358-5.38,0c-0.881,0.165-1.734,0.44-2.573,0.784 c-0.826,0.344-1.624,0.771-2.367,1.266c-0.757,0.495-1.459,1.073-2.092,1.706s-1.211,1.335-1.72,2.092 c-0.495,0.743-0.922,1.541-1.266,2.367c-0.344,0.839-0.605,1.706-0.784,2.587s-0.261,1.789-0.261,2.683 c0,0.894,0.083,1.803,0.261,2.683s0.44,1.748,0.784,2.573c0.344,0.839,0.771,1.638,1.266,2.381 c0.509,0.757,1.087,1.459,1.72,2.092c0.633,0.633,1.335,1.211,2.092,1.706c0.743,0.495,1.541,0.922,2.367,1.266 c0.839,0.344,1.706,0.605,2.573,0.784c0.894,0.179,1.803,0.275,2.697,0.275s1.803-0.096,2.683-0.275s1.748-0.44,2.573-0.784 c0.826-0.344,1.638-0.771,2.381-1.266c0.757-0.495,1.459-1.073,2.092-1.706c0.633-0.633,1.211-1.335,1.706-2.092 c0.495-0.743,0.922-1.541,1.266-2.381c0.344-0.826,0.605-1.693,0.784-2.573s0.275-1.789,0.275-2.683 C210.34,221.761,210.244,220.853,210.065,219.972z\"></path> </g> </g> <g> <g> <path d=\"M111.512,133.421c-34.029,0-61.713,27.684-61.713,61.713c0,34.029,27.684,61.713,61.713,61.713 s61.713-27.684,61.713-61.713C173.225,161.105,145.539,133.421,111.512,133.421z M111.512,229.324 c-18.854,0-34.191-15.338-34.191-34.191s15.338-34.191,34.191-34.191s34.191,15.338,34.191,34.191 S130.364,229.324,111.512,229.324z\"></path> </g> </g> <g> <g> <path d=\"M400.488,133.421c-34.029,0-61.713,27.684-61.713,61.713c0,34.029,27.684,61.713,61.713,61.713 c34.029,0,61.713-27.684,61.713-61.713C462.201,161.105,434.516,133.421,400.488,133.421z M400.488,229.324 c-18.852,0-34.191-15.338-34.191-34.191s15.338-34.191,34.191-34.191c18.854,0,34.191,15.338,34.191,34.191 S419.34,229.324,400.488,229.324z\"></path> </g> </g> </g></svg>";
    var svg_books = svg_bok;
    var svg_songs = "<svg fill=\"currentColor\" xmlns=\"http://www.w3.org/2000/svg\" xmlns:xlink=\"http://www.w3.org/1999/xlink\" viewBox=\"0 0 512 512\" xml:space=\"preserve\" ><g id=\"SVGRepo_bgCarrier\" stroke-width=\"0\"></g><g id=\"SVGRepo_tracerCarrier\" stroke-linecap=\"round\" stroke-linejoin=\"round\"></g><g id=\"SVGRepo_iconCarrier\"> <g> <path class=\"st0\" d=\"M443.643,0v326.061c0,23.864-26.356-3.965-78.048,1.992c-66.323,8.226-113.17,60.232-112.999,109.071 c0.17,48.874,54.068,81.851,120.338,73.616c78.156-3.75,128.035-54.562,127.855-103.445V0H443.643z\"></path> <rect x=\"11.211\" y=\"6.109\" class=\"st0\" width=\"347.942\" height=\"59.254\"></rect> <rect x=\"11.211\" y=\"132.826\" class=\"st0\" width=\"347.942\" height=\"59.253\"></rect> <path class=\"st0\" d=\"M11.211,386.257v59.246h187.8c-0.342-3.32-0.566-6.684-0.574-10.101c-0.054-17.019,3.57-33.607,10.19-49.144 H11.211z\"></path> <path class=\"st0\" d=\"M342.809,290.698c5.589-0.637,10.998-0.951,16.345-1.05v-30.106H11.211v59.244h255.136 C288.381,304.234,314.505,294.205,342.809,290.698z\"></path> </g> </g></svg>";
    var svg_account = "<svg fill=\"currentColor\" viewBox=\"0 0 24 24\" xmlns=\"http://www.w3.org/2000/svg\"><g id=\"SVGRepo_bgCarrier\" stroke-width=\"0\"></g><g id=\"SVGRepo_tracerCarrier\" stroke-linecap=\"round\" stroke-linejoin=\"round\"></g><g id=\"SVGRepo_iconCarrier\"><title>Account Settings</title><path d=\"M9.6,3.32a3.86,3.86,0,1,0,3.86,3.85A3.85,3.85,0,0,0,9.6,3.32M16.35,11a.26.26,0,0,0-.25.21l-.18,1.27a4.63,4.63,0,0,0-.82.45l-1.2-.48a.3.3,0,0,0-.3.13l-1,1.66a.24.24,0,0,0,.06.31l1,.79a3.94,3.94,0,0,0,0,1l-1,.79a.23.23,0,0,0-.06.3l1,1.67c.06.13.19.13.3.13l1.2-.49a3.85,3.85,0,0,0,.82.46l.18,1.27a.24.24,0,0,0,.25.2h1.93a.24.24,0,0,0,.23-.2l.18-1.27a5,5,0,0,0,.81-.46l1.19.49c.12,0,.25,0,.32-.13l1-1.67a.23.23,0,0,0-.06-.3l-1-.79a4,4,0,0,0,0-.49,2.67,2.67,0,0,0,0-.48l1-.79a.25.25,0,0,0,.06-.31l-1-1.66c-.06-.13-.19-.13-.31-.13L19.5,13a4.07,4.07,0,0,0-.82-.45l-.18-1.27a.23.23,0,0,0-.22-.21H16.46M9.71,13C5.45,13,2,14.7,2,16.83v1.92h9.33a6.65,6.65,0,0,1,0-5.69A13.56,13.56,0,0,0,9.71,13m7.6,1.43a1.45,1.45,0,1,1,0,2.89,1.45,1.45,0,0,1,0-2.89Z\"></path></g></svg>";
    var svg_full = "<svg  fill=\"currentColor\" viewBox=\"0 0 24 24\" fill=\"none\" xmlns=\"http://www.w3.org/2000/svg\"><path d=\"M4 1.5C2.61929 1.5 1.5 2.61929 1.5 4V8.5C1.5 9.05228 1.94772 9.5 2.5 9.5H3.5C4.05228 9.5 4.5 9.05228 4.5 8.5V4.5H8.5C9.05228 4.5 9.5 4.05228 9.5 3.5V2.5C9.5 1.94772 9.05228 1.5 8.5 1.5H4Z\" /><path d=\"M20 1.5C21.3807 1.5 22.5 2.61929 22.5 4V8.5C22.5 9.05228 22.0523 9.5 21.5 9.5H20.5C19.9477 9.5 19.5 9.05228 19.5 8.5V4.5H15.5C14.9477 4.5 14.5 4.05228 14.5 3.5V2.5C14.5 1.94772 14.9477 1.5 15.5 1.5H20Z\" /><path d=\"M20 22.5C21.3807 22.5 22.5 21.3807 22.5 20V15.5C22.5 14.9477 22.0523 14.5 21.5 14.5H20.5C19.9477 14.5 19.5 14.9477 19.5 15.5V19.5H15.5C14.9477 19.5 14.5 19.9477 14.5 20.5V21.5C14.5 22.0523 14.9477 22.5 15.5 22.5H20Z\" /><path d=\"M1.5 20C1.5 21.3807 2.61929 22.5 4 22.5H8.5C9.05228 22.5 9.5 22.0523 9.5 21.5V20.5C9.5 19.9477 9.05228 19.5 8.5 19.5H4.5V15.5C4.5 14.9477 4.05228 14.5 3.5 14.5H2.5C1.94772 14.5 1.5 14.9477 1.5 15.5V20Z\" /></svg>";
    var svg_exit_full = '<svg fill="currentColor" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg"><path d="M7 9.5H2.5V5M17 9.5h4.5V5M7 14.5H2.5V19M17 14.5h4.5V19" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/></svg>';
    var svg_back_chevron = '<svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg" aria-hidden="true"><path d="M14.5 5.5L8 12l6.5 6.5" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/></svg>';
    var svg_settings = '<svg version="1.1" width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1" stroke-linecap="round" stroke-linejoin="round" class="lucide lucide-settings shell-nav-icon" aria-hidden="true" data-variant="outline"><path d="M12.22 2h-.44a2 2 0 0 0-2 2v.18a2 2 0 0 1-1 1.73l-.43.25a2 2 0 0 1-2 0l-.15-.08a2 2 0 0 0-2.73.73l-.22.38a2 2 0 0 0 .73 2.73l.15.1a2 2 0 0 1 1 1.72v.51a2 2 0 0 1-1 1.74l-.15.09a2 2 0 0 0-.73 2.73l.22.38a2 2 0 0 0 2.73.73l.15-.08a2 2 0 0 1 2 0l.43.25a2 2 0 0 1 1 1.73V20a2 2 0 0 0 2 2h.44a2 2 0 0 0 2-2v-.18a2 2 0 0 1 1-1.73l.43-.25a2 2 0 0 1 2 0l.15.08a2 2 0 0 0 2.73-.73l.22-.39a2 2 0 0 0-.73-2.73l-.15-.08a2 2 0 0 1-1-1.74v-.5a2 2 0 0 1 1-1.74l.15-.09a2 2 0 0 0 .73-2.73l-.22-.38a2 2 0 0 0-2.73-.73l-.15.08a2 2 0 0 1-2 0l-.43-.25a2 2 0 0 1-1-1.73V4a2 2 0 0 0-2-2z"></path><circle cx="12" cy="12" r="3"></circle></svg>';
    var svg_menu = "<svg fill=\"currentColor\" width=\"800px\" height=\"800px\" viewBox=\"0 0 20 20\" xmlns=\"http://www.w3.org/2000/svg\" fill=\"none\"><path fill-rule=\"evenodd\" d=\"M19 4a1 1 0 01-1 1H2a1 1 0 010-2h16a1 1 0 011 1zm0 6a1 1 0 01-1 1H2a1 1 0 110-2h16a1 1 0 011 1zm-1 7a1 1 0 100-2H2a1 1 0 100 2h16z\"/></svg>";
	var svg_play = '<svg version="1.1" width="22" height="22" viewBox="0 0 64 64" fill="currentColor" style="width:22px;height:22px"><path d="M18.4,57V7l39.3,25L18.4,57z"></path></svg>';
	var svg_pause = '<svg version="1.1" width="22" height="22" viewBox="0 0 64 64" fill="currentColor" style="width: 20px; height: 20px;"><path d="M39.1,57V7h14.3v50H39.1z M10.6,57V7h14.3v50H10.6z"></path></svg>';
    
	// Expose playback icons to the page-level controls monitor, which runs outside this scope.
    window.ScorikaSvgPlay = svg_play;
    window.ScorikaSvgPause = svg_pause;
    window.ScorikaSetPlaybackButtonIcon = function(button, isPlaying) {
        if (!button) return;
        var state = isPlaying ? "pause" : "play";
        if (button.getAttribute("data-playback-icon-state") === state) return;
        button.innerHTML = isPlaying ? window.ScorikaSvgPause : window.ScorikaSvgPlay;
        button.setAttribute("data-playback-icon-state", state);
        button.setAttribute("aria-label", isPlaying ? "Pause" : "Play");
        button.title = isPlaying ? "Pause" : "Play";
    };
	var svg_repeat = '<svg xmlns="http://www.w3.org/2000/svg" width="32" height="32" fill="none"><g filter="url(#a)"><rect width="27.875" height="27.875" x="1.8553" y="2.4375" fill="url(#b)" rx="3.6"/><rect width="27.875" height="27.875" x="1.8553" y="2.4375" fill="url(#c)" rx="3.6"/></g><g filter="url(#d)"><path stroke="url(#e)" stroke-linecap="round" stroke-width="1.5" d="M28.0428 4.9375v22.875"/></g><g filter="url(#f)"><path stroke="url(#g)" stroke-linecap="round" stroke-width="1.5" d="M5.3191 4.25h21.7813"/></g><g fill="#579fff" filter="url(#h)"><path d="m25.6541 10.5984-3.3992-3.108c-.2391-.2392-.6549-.0624-.6653.2806v1.2682c0 .1975-.1559.3638-.3638.3638H11.361c-3.0666.0104-5.5718 2.4844-5.5718 5.5406v3.1509c0 .3222.3639.4781.603.2702l2.2453-2.0582a.332.332 0 0 0 .1143-.2494v-1.1032c0-1.4449 1.1747-2.6195 2.6196-2.6195l9.8648.0312c.1975 0 .3638.1663.3638.3638v1.2682c0 .343.4054.5302.6549.2911l3.3992-3.1185c.1767-.156.1767-.4158 0-.5718M5.9244 22.1514l3.3992 3.1081c.239.2391.6548.0624.6652-.2806v-1.2682c0-.1975.156-.3638.3639-.3638h9.8648c3.0665-.0104 5.5717-2.4844 5.5717-5.5406v-3.1135c0-.3222-.3638-.4781-.6029-.2702l-2.2453 2.0582a.332.332 0 0 0-.1143.2495v1.0656c0 1.4449-1.1747 2.6196-2.6196 2.6196l-9.8648-.0312c-.1975 0-.3638-.1663-.3638-.3638v-1.2682c0-.3431-.4055-.5302-.655-.2911l-3.3991 3.1185c-.1767.1559-.1767.4158 0 .5717"/></g><g fill="#fcf2ff" filter="url(#i)"><path d="m25.6541 10.5984-3.3992-3.108c-.2391-.2392-.6549-.0624-.6653.2806v1.2682c0 .1975-.1559.3638-.3638.3638H11.361c-3.0666.0104-5.5718 2.4844-5.5718 5.5406v3.1509c0 .3222.3639.4781.603.2702l2.2453-2.0582a.332.332 0 0 0 .1143-.2494v-1.1032c0-1.4449 1.1747-2.6195 2.6196-2.6195l9.8648.0312c.1975 0 .3638.1663.3638.3638v1.2682c0 .343.4054.5302.6549.2911l3.3992-3.1185c.1767-.156.1767-.4158 0-.5718M5.9244 22.1514l3.3992 3.1081c.239.2391.6548.0624.6652-.2806v-1.2682c0-.1975.156-.3638.3639-.3638h9.8648c3.0665-.0104 5.5717-2.4844 5.5717-5.5406v-3.1135c0-.3222-.3638-.4781-.6029-.2702l-2.2453 2.0582a.332.332 0 0 0-.1143.2495v1.0656c0 1.4449-1.1747 2.6196-2.6196 2.6196l-9.8648-.0312c-.1975 0-.3638-.1663-.3638-.3638v-1.2682c0-.3431-.4055-.5302-.655-.2911l-3.3991 3.1185c-.1767.1559-.1767.4158 0 .5717"/></g><defs><filter id="a" width="28.875" height="28.875" x="1.8553" y="1.4375" color-interpolation-filters="sRGB" filterUnits="userSpaceOnUse"><feFlood flood-opacity="0" result="BackgroundImageFix"/><feBlend in="SourceGraphic" in2="BackgroundImageFix" result="shape"/><feColorMatrix in="SourceAlpha" result="hardAlpha" values="0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 127 0"/><feOffset dx="1" dy="-1"/><feGaussianBlur stdDeviation="1.5"/><feComposite in2="hardAlpha" k2="-1" k3="1" operator="arithmetic"/><feColorMatrix values="0 0 0 0 0.188235 0 0 0 0 0.470588 0 0 0 0 0.843137 0 0 0 1 0"/><feBlend in2="shape" result="effect1_innerShadow_18590_1335"/><feColorMatrix in="SourceAlpha" result="hardAlpha" values="0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 127 0"/><feOffset dy="-1"/><feGaussianBlur stdDeviation="1.5"/><feComposite in2="hardAlpha" k2="-1" k3="1" operator="arithmetic"/><feColorMatrix values="0 0 0 0 0.27451 0 0 0 0 0.34902 0 0 0 0 0.8 0 0 0 1 0"/><feBlend in2="effect1_innerShadow_18590_1335" result="effect2_innerShadow_18590_1335"/></filter><filter id="d" width="5.5" height="28.375" x="25.2928" y="2.1875" color-interpolation-filters="sRGB" filterUnits="userSpaceOnUse"><feFlood flood-opacity="0" result="BackgroundImageFix"/><feBlend in="SourceGraphic" in2="BackgroundImageFix" result="shape"/><feGaussianBlur result="effect1_foregroundBlur_18590_1335" stdDeviation="1"/></filter><filter id="f" width="27.2812" height="5.5" x="2.5692" y="1.5" color-interpolation-filters="sRGB" filterUnits="userSpaceOnUse"><feFlood flood-opacity="0" result="BackgroundImageFix"/><feBlend in="SourceGraphic" in2="BackgroundImageFix" result="shape"/><feGaussianBlur result="effect1_foregroundBlur_18590_1335" stdDeviation="1"/></filter><filter id="h" width="22" height="19.9891" x="4.7893" y="6.3804" color-interpolation-filters="sRGB" filterUnits="userSpaceOnUse"><feFlood flood-opacity="0" result="BackgroundImageFix"/><feBlend in="SourceGraphic" in2="BackgroundImageFix" result="shape"/><feGaussianBlur result="effect1_foregroundBlur_18590_1335" stdDeviation=".5"/></filter><filter id="i" width="21" height="18.9891" x="5.1893" y="6.9804" color-interpolation-filters="sRGB" filterUnits="userSpaceOnUse"><feFlood flood-opacity="0" result="BackgroundImageFix"/><feBlend in="SourceGraphic" in2="BackgroundImageFix" result="shape"/><feColorMatrix in="SourceAlpha" result="hardAlpha" values="0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 127 0"/><feOffset dx="-.6" dy=".6"/><feGaussianBlur stdDeviation=".5"/><feComposite in2="hardAlpha" k2="-1" k3="1" operator="arithmetic"/><feColorMatrix values="0 0 0 0 0.866667 0 0 0 0 0.819608 0 0 0 0 0.941176 0 0 0 1 0"/><feBlend in2="shape" result="effect1_innerShadow_18590_1335"/><feColorMatrix in="SourceAlpha" result="hardAlpha" values="0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 127 0"/><feOffset dx=".4" dy="-.4"/><feGaussianBlur stdDeviation=".5"/><feComposite in2="hardAlpha" k2="-1" k3="1" operator="arithmetic"/><feColorMatrix values="0 0 0 0 1 0 0 0 0 0.988235 0 0 0 0 1 0 0 0 1 0"/><feBlend in2="effect1_innerShadow_18590_1335" result="effect2_innerShadow_18590_1335"/></filter><linearGradient id="b" x1="15.7928" x2="15.7928" y1="6.012" y2="39.2647" gradientUnits="userSpaceOnUse"><stop stop-color="#5cb7ff"/><stop offset="1" stop-color="#4878dd"/></linearGradient><linearGradient id="e" x1="28.5428" x2="28.5428" y1="4.9375" y2="27.8125" gradientUnits="userSpaceOnUse"><stop stop-color="#7fd9ff"/><stop offset="1" stop-color="#639df4"/></linearGradient><linearGradient id="g" x1="28.2567" x2="2.7254" y1="4.5" y2="4.5" gradientUnits="userSpaceOnUse"><stop stop-color="#7dd8ff"/><stop offset="1" stop-color="#5db6ff"/></linearGradient><radialGradient id="c" cx="0" cy="0" r="1" gradientTransform="matrix(-2 1 -2 -2 27.5115 4.5313)" gradientUnits="userSpaceOnUse"><stop stop-color="#7bd7ff"/><stop offset="1" stop-color="#7bd7ff" stop-opacity="0"/></radialGradient></defs></svg>';
	var svg_keyboard = '<svg width="32" height="32" viewBox="0 0 32 32" fill="currentColor" ><path d="M3.03571 2H29.9643C30.5363 2 31 2.44772 31 3V28C31 29.1046 30.0726 30 28.9286 30H4.07143C2.92741 30 2 29.1046 2 28V3C2 2.44772 2.46371 2 3.03571 2ZM30 9H25V21C25 21.5523 24.5523 22 24 22V28C24 28.5523 24.4477 29 25 29H29C29.5523 29 30 28.5523 30 28V9ZM22 9H18V21C18 21.5523 17.5523 22 17 22V28C17 28.5523 17.4477 29 18 29H22C22.5523 29 23 28.5523 23 28V22C22.4477 22 22 21.5523 22 21V9ZM15 9H11V21C11 21.5523 10.5523 22 10 22V28C10 28.5523 10.4477 29 11 29H15C15.5523 29 16 28.5523 16 28V22C15.4477 22 15 21.5523 15 21V9ZM8 9H3V28C3 28.5523 3.44772 29 4 29H8C8.55228 29 9 28.5523 9 28V22C8.44772 22 8 21.5523 8 21V9Z" /></svg>';
	var svg_piano = '<svg version="1.1" id="Layer_2" x="0px" y="0px" viewBox="0 0 128 128" style="enable-background:new 0 0 128 128;" xml:space="preserve"><g><path style="fill:none;" d="M117.39,124H10.61C6.96,124,4,121.04,4,117.39V16h120v101.39C124,121.04,121.04,124,117.39,124z"/><g><path style="fill:#FFFFFF;" d="M27.7,116.35H12.87c-2.8,0-5.06-2.27-5.06-5.06v-85.8h24.95v85.8C32.76,114.09,30.49,116.35,27.7,116.35z"/></g><g><path style="fill:#FFFFFF;" d="M56.84,116.35H42.02c-2.8,0-5.06-2.27-5.06-5.06v-85.8H61.9v85.8C61.9,114.09,59.64,116.35,56.84,116.35z"/></g><g><path style="fill:#FFFFFF;" d="M85.98,116.35H71.16c-2.8,0-5.06-2.27-5.06-5.06v-85.8h24.95v85.8C91.04,114.09,88.78,116.35,85.98,116.35z"/></g><g><path style="fill:#FFFFFF;" d="M115.13,116.35H100.3c-2.8,0-5.06-2.27-5.06-5.06v-85.8h24.95v85.8C120.19,114.09,117.92,116.35,115.13,116.35z"/></g><path d="M124,8.47C124,6,122,4,119.53,4H8.47C6,4,4,6,4,8.47V28h22.54v52.4c0,1.21,1.15,2.2,2.56,2.2h5.75h5.75c1.42,0,2.56-0.98,2.56-2.2V28h12.51v52.4c0,1.21,1.15,2.2,2.56,2.2H64h5.75c1.42,0,2.56-0.98,2.56-2.2V28h12.51v52.4c0,1.21,1.15,2.2,2.56,2.2h5.75h5.75c1.42,0,2.56-0.98,2.56-2.2V28H124V8.47z"/><rect x="4" y="4" style="fill:#757575;" width="120" height="6.65"/><path style="fill:#757575;" d="M97.42,80.25h-8.55c-0.84,0-1.52-0.68-1.52-1.52v-7.21c0-0.84.68-1.52,1.52-1.52h8.55c.84,0,1.52.68,1.52,1.52v7.21C98.93,79.57,98.25,80.25,97.42,80.25z"/><path style="fill:#757575;" d="M68.27,80.25h-8.55c-.84,0-1.52-.68-1.52-1.52v-7.21c0-.84.68-1.52 1.52-1.52h8.55c.84 0 1.52.68 1.52 1.52v7.21C69.79 79.57 69.11 80.25 68.27 80.25z"/><path style="fill:#757575;" d="M39.13 80.25h-8.55c-.84 0-1.52-.68-1.52-1.52v-7.21c0-.84.68-1.52 1.52-1.52h8.55c.84 0 1.52.68 1.52 1.52v7.21C40.65 79.57 39.97 80.25 39.13 80.25z"/></g></svg>';
	var svg_control = '<svg viewBox="0 0 36 36"><path fill="#CCD6DD" d="M36 32c0 2.209-1.791 4-4 4H4c-2.209 0-4-1.791-4-4V4c0-2.209 1.791-4 4-4h28c2.209 0 4 1.791 4 4v28z"/><circle fill="#67757F" cx="27" cy="20.6" r=".686"/><circle fill="#67757F" cx="30.2" cy="21.515" r=".686"/><circle fill="#67757F" cx="23.8" cy="21.515" r=".686"/><circle fill="#67757F" cx="21.514" cy="23.8" r=".686"/><circle fill="#67757F" cx="20.6" cy="27" r=".686"/><circle fill="#67757F" cx="32.486" cy="23.8" r=".686"/><circle fill="#DA2F47" cx="33.401" cy="27" r=".686"/><circle cx="27" cy="27" r="4.881"/><circle fill="#292F33" cx="27" cy="27" r="3.994"/><path fill="#E1E8ED" d="M28.182 24.118l-1.697 2.824c-.134.223-.062.512.161.646s.512.062.646-.161l1.697-2.824c.134-.223.062-.512-.161-.646-.223-.133-.512-.061-.646.161z"/><circle fill="#67757F" cx="9" cy="20.6" r=".686"/><circle fill="#67757F" cx="12.2" cy="21.515" r=".686"/><circle fill="#67757F" cx="5.8" cy="21.515" r=".686"/><circle fill="#67757F" cx="3.514" cy="23.8" r=".686"/><circle fill="#67757F" cx="2.6" cy="27" r=".686"/><circle fill="#67757F" cx="14.486" cy="23.8" r=".686"/><circle fill="#DA2F47" cx="15.401" cy="27" r=".686"/><circle cx="9" cy="27" r="4.881"/><circle fill="#292F33" cx="9.001" cy="26.999" r="3.994"/><path fill="#E1E8ED" d="M6.099 25.868l2.853 1.647c.225.13.513.053.643-.172.13-.225.053-.513-.172-.643L6.57 25.053c-.226-.13-.513-.053-.643.172-.13.225-.053.513.172.643z"/><circle fill="#67757F" cx="27" cy="3.6" r=".686"/><circle fill="#67757F" cx="30.2" cy="4.515" r=".686"/><circle fill="#67757F" cx="23.8" cy="4.515" r=".686"/><circle fill="#67757F" cx="21.514" cy="6.8" r=".686"/><circle fill="#67757F" cx="20.6" cy="10" r=".686"/><circle fill="#67757F" cx="32.486" cy="6.8" r=".686"/><circle fill="#DA2F47" cx="33.401" cy="10" r=".686"/><circle cx="27" cy="10" r="4.881"/><circle fill="#292F33" cx="27.001" cy="10" r="3.994"/><path fill="#E1E8ED" d="M25.011 7.603l1.697 2.824c.134.223.423.295.646.161.223-.134.295-.423.161-.646l-1.696-2.824c-.134-.223-.423-.295-.646-.161-.224.134-.296.424-.162.646z"/><circle fill="#67757F" cx="9" cy="3.6" r=".686"/><circle fill="#67757F" cx="12.2" cy="4.515" r=".686"/><circle fill="#67757F" cx="5.8" cy="4.515" r=".686"/><circle fill="#67757F" cx="3.514" cy="6.8" r=".686"/><circle fill="#67757F" cx="2.6" cy="10" r=".686"/><circle fill="#67757F" cx="14.486" cy="6.8" r=".686"/><circle fill="#DA2F47" cx="15.401" cy="10" r=".686"/><circle cx="9" cy="9.999" r="4.881"/><circle fill="#292F33" cx="8.999" cy="10" r="3.994"/><path fill="#E1E8ED" d="M11.431 8.053L8.578 9.7c-.225.13-.302.418-.172.643.13.225.418.302.643.172l2.853-1.647c.225-.13.302-.418.172-.643-.131-.225-.419-.302-.643-.172z"/></svg>';
	var svg_sustian = '<svg viewBox="176 -1949 2460 2460"><path d="M2125 -1294H2556V-288Q2556 -214 2527.5 -148.5Q2499 -83 2450.5 -34.0Q2402 15 2336.5 43.5Q2271 72 2197 72Q2112 72 2036.0 34.0Q1960 -4 1909 -72Q1858 -4 1782.5 34.0Q1707 72 1622 72Q1558 72 1498.5 49.5Q1439 27 1391 -15Q1368 83 1315.0 164.5Q1262 246 1188.0 305.5Q1114 365 1022.5 398.0Q931 431 831 431Q712 431 607.5 385.5Q503 340 425.0 262.0Q347 184 301.5 79.5Q256 -25 256 -144Q256 -217 274.5 -287.5Q293 -358 328.0 -421.0Q363 -484 412.5 -537.0Q462 -590 524 -629Q433 -684 380.5 -774.0Q328 -864 328 -971Q328 -1047 355.5 -1115.5Q383 -1184 431.5 -1237.0Q480 -1290 545.5 -1323.5Q611 -1357 687 -1364V-1869H2125Z" fill="#000000"/><path d="M831 -1725H975V-971Q975 -919 955.0 -873.0Q935 -827 901.0 -793.0Q867 -759 821.0 -739.0Q775 -719 723 -719Q671 -719 625.0 -739.0Q579 -759 545.0 -793.0Q511 -827 491.5 -873.0Q472 -919 472 -971Q472 -1023 492.0 -1068.5Q512 -1114 546.0 -1148.0Q580 -1182 625.5 -1202.0Q671 -1222 723 -1222Q751 -1222 778.0 -1215.5Q805 -1209 831 -1198Z" fill="#b4a0ff"/><path d="M1118 -1725H1981V-1294H1262V-144Q1262 -55 1228.0 23.5Q1194 102 1135.5 160.5Q1077 219 998.5 253.0Q920 287 831 287Q742 287 663.5 253.0Q585 219 526.5 160.5Q468 102 434.0 23.5Q400 -55 400 -144Q400 -233 434.0 -311.5Q468 -390 526.5 -448.5Q585 -507 663.5 -541.0Q742 -575 831 -575Q912 -575 985.0 -546.5Q1058 -518 1118 -464Z" fill="#735bc1"/><path d="M1693 -1150H2412V-288Q2412 -243 2395.0 -204.0Q2378 -165 2349.0 -135.5Q2320 -106 2281.0 -89.0Q2242 -72 2197 -72Q2152 -72 2113.0 -89.0Q2074 -106 2044.5 -135.5Q2015 -165 1998.0 -204.0Q1981 -243 1981 -288Q1981 -333 1998.0 -372.0Q2015 -411 2044.5 -440.0Q2074 -469 2113.0 -486.0Q2152 -503 2197 -503Q2233 -503 2268 -491V-863H1837V-288Q1837 -243 1820.0 -204.0Q1803 -165 1774.0 -135.5Q1745 -106 1706.0 -89.0Q1667 -72 1622 -72Q1577 -72 1538.0 -89.0Q1499 -106 1469.5 -135.5Q1440 -165 1423.0 -204.0Q1406 -243 1406 -288Q1406 -333 1423.0 -372.0Q1440 -411 1469.5 -440.0Q1499 -469 1538.0 -486.0Q1577 -503 1622 -503Q1658 -503 1693 -491Z" fill="#886ce4"/></svg>';
	var svg_gear = '<svg viewBox="0 -1813 2443 2188" width="256" height="256"><path fill="rgba(204,204,204,1)" fill-rule="nonzero" d="M1362,215 L1337,215 L1178,375 L703,256 L703,-13 L643,-72 L375,-72 L256,-547 L415,-707 L415,-731 L256,-890 L375,-1366 L643,-1366 L703,-1425 L703,-1694 L1178,-1813 L1337,-1653 L1362,-1653 L1521,-1813 L1996,-1694 L1996,-1425 L2056,-1366 L2324,-1366 L2443,-890 L2284,-731 L2284,-707 L2443,-547 L2324,-72 L2056,-72 L1996,-13 L1996,256 L1521,375 L1362,215 Z"/><path fill="rgba(229,229,229,1)" fill-rule="nonzero" d="M2140,-647 L2284,-503 L2212,-216 L1996,-216 L1853,-72 L1853,144 L1565,215 L1421,72 L1278,72 L1134,215 L846,144 L846,-72 L703,-216 L487,-216 L415,-503 L559,-647 L559,-791 L415,-935 L487,-1222 L703,-1222 L846,-1366 L846,-1581 L1134,-1653 L1278,-1510 L1421,-1510 L1565,-1653 L1853,-1581 L1853,-1366 L1996,-1222 L2212,-1222 L2284,-935 L2140,-791 L2140,-647 Z"/><path fill="rgba(117,117,117,1)" fill-rule="nonzero" d="M1350,-1294 Q1468,-1294 1573,-1248.5 Q1678,-1203 1756,-1125 Q1834,-1047 1879.5,-942 Q1925,-837 1925,-719 Q1925,-600 1879.5,-495.5 Q1834,-391 1756,-313 Q1678,-235 1573,-189.5 Q1468,-144 1350,-144 Q1231,-144 1126,-189 Q1021,-234 943,-312 Q865,-390 820,-495 Q775,-600 775,-719 Q775,-838 820,-943 Q865,-1048 943,-1126 Q1021,-1204 1126,-1249 Q1231,-1294 1350,-1294 Z M1350,-216 Q1454,-216 1545.5,-255.5 Q1637,-295 1705.5,-363.5 Q1774,-432 1813.5,-523.5 Q1853,-615 1853,-719 Q1853,-823 1813.5,-914.5 Q1774,-1006 1705.5,-1074.5 Q1637,-1143 1545.5,-1182.5 Q1454,-1222 1350,-1222 Q1246,-1222 1154.5,-1182.5 Q1063,-1143 994.5,-1074.5 Q926,-1006 886,-914.5 Q846,-823 846,-719 Q846,-615 885.5,-523 Q925,-431 993.5,-363 Q1062,-295 1154,-255.5 Q1246,-216 1350,-216 Z"/><path fill="rgba(204,204,204,1)" fill-rule="nonzero" d="M1350,-288 Q1260,-288 1181.5,-321.5 Q1103,-355 1044.5,-413.5 Q986,-472 952,-550.5 Q918,-629 918,-719 Q918,-809 952,-887.5 Q986,-966 1044.5,-1024.5 Q1103,-1083 1181.5,-1116.5 Q1260,-1150 1350,-1150 Q1439,-1150 1517.5,-1116 Q1596,-1082 1654.5,-1023.5 Q1713,-965 1747,-886.5 Q1781,-808 1781,-719 Q1781,-630 1747,-551.5 Q1713,-473 1654.5,-414.5 Q1596,-356 1517.5,-322 Q1439,-288 1350,-288 Z"/><path fill="rgba(0,0,0,1)" fill-rule="nonzero" d="M1350,-503 Q1305,-503 1266,-520 Q1227,-537 1197.5,-566.5 Q1168,-596 1151,-635 Q1134,-674 1134,-719 Q1134,-764 1151,-803 Q1168,-842 1197.5,-871.5 Q1227,-901 1266,-918 Q1305,-935 1350,-935 Q1395,-935 1434,-918 Q1473,-901 1502,-871.5 Q1531,-842 1548,-803 Q1565,-764 1565,-719 Q1565,-674 1548,-635 Q1531,-596 1502,-566.5 Q1473,-537 1434,-520 Q1395,-503 1350,-503 Z"/></svg>';
	var svg_score = '<svg viewBox="176 -1949 2460 2460"><path d="M1825 -1438H2556V0H1903Q1905 14 1906.0 26.5Q1907 39 1907 53Q1907 131 1874.5 200.0Q1842 269 1787.0 320.5Q1732 372 1661.0 401.5Q1590 431 1514 431Q1432 431 1360.0 400.0Q1288 369 1234.0 315.5Q1180 262 1149.0 190.0Q1118 118 1118 36V0H256V-1438H1208Q1200 -1465 1195.0 -1492.5Q1190 -1520 1190 -1549Q1190 -1615 1217.0 -1673.0Q1244 -1731 1289.0 -1774.5Q1334 -1818 1393.0 -1843.5Q1452 -1869 1517 -1869Q1584 -1869 1642.0 -1843.5Q1700 -1818 1743.5 -1774.0Q1787 -1730 1812.0 -1671.0Q1837 -1612 1837 -1546Q1837 -1490 1825 -1438Z" fill="#000000"/><path d="M977 -216Q994 -196 1012.5 -178.5Q1031 -161 1051 -144H400V-1294H1203L1131 -1222H543V-935H905Q897 -917 889.0 -899.0Q881 -881 874 -863H543V-575H833Q835 -557 836.5 -539.0Q838 -521 842 -503H543V-216ZM2412 -1222H1716Q1730 -1239 1743.0 -1256.5Q1756 -1274 1767 -1294H2412ZM1872 -144 1870 -154Q1900 -183 1926 -216H2412V-144ZM2412 -863H1960Q1933 -902 1900 -935H2412ZM2412 -503H2048Q2050 -521 2051.5 -539.0Q2053 -557 2053 -575H2412Z" fill="#757575"/><path d="M1909 -575Q1909 -463 1856.0 -367.5Q1803 -272 1709 -211L1759 9Q1764 32 1764 51Q1764 100 1742.5 143.0Q1721 186 1686.0 218.0Q1651 250 1606.0 268.5Q1561 287 1514 287Q1462 287 1416.0 267.5Q1370 248 1336.0 214.0Q1302 180 1282.0 134.0Q1262 88 1262 36Q1262 14 1270.5 -6.0Q1279 -26 1293.5 -40.5Q1308 -55 1327.5 -63.5Q1347 -72 1370 -72Q1392 -72 1412.0 -63.5Q1432 -55 1446.5 -40.5Q1461 -26 1469.5 -6.0Q1478 14 1478 36Q1478 59 1469.0 78.5Q1460 98 1445.0 112.5Q1430 127 1410.0 135.5Q1390 144 1368 144Q1393 177 1430.5 196.0Q1468 215 1510 215Q1546 215 1579.0 201.5Q1612 188 1637.5 164.5Q1663 141 1678.0 109.5Q1693 78 1693 41Q1693 14 1688.0 -14.0Q1683 -42 1676.5 -70.0Q1670 -98 1662.0 -125.5Q1654 -153 1648 -179Q1595 -157 1547.0 -150.5Q1499 -144 1442 -144Q1345 -144 1260.0 -180.5Q1175 -217 1111.5 -280.5Q1048 -344 1011.5 -429.0Q975 -514 975 -611Q975 -668 986.5 -726.0Q998 -784 1019.5 -838.5Q1041 -893 1072.5 -942.5Q1104 -992 1143 -1034Q1163 -1055 1184.5 -1074.5Q1206 -1094 1226 -1114L1392 -1280L1338 -1511Q1334 -1527 1334 -1546Q1334 -1583 1348.5 -1616.0Q1363 -1649 1388.0 -1673.0Q1413 -1697 1446.5 -1711.0Q1480 -1725 1517 -1725Q1554 -1725 1586.0 -1710.5Q1618 -1696 1642.0 -1671.5Q1666 -1647 1679.5 -1614.5Q1693 -1582 1693 -1546Q1693 -1482 1676.0 -1434.5Q1659 -1387 1630.5 -1347.5Q1602 -1308 1564.5 -1272.0Q1527 -1236 1486 -1194L1545 -935Q1621 -935 1687.0 -907.5Q1753 -880 1802.5 -831.5Q1852 -783 1880.5 -717.0Q1909 -651 1909 -575ZM1478 -252Q1516 -252 1553.5 -255.0Q1591 -258 1626 -272L1512 -761Q1463 -732 1434.5 -682.0Q1406 -632 1406 -575Q1406 -533 1426.0 -495.0Q1446 -457 1478 -431Q1433 -431 1394.0 -448.0Q1355 -465 1325.5 -494.5Q1296 -524 1279.0 -563.0Q1262 -602 1262 -647Q1262 -695 1277.5 -739.5Q1293 -784 1321.5 -821.0Q1350 -858 1388.5 -885.0Q1427 -912 1474 -925L1426 -1134Q1388 -1096 1349.0 -1059.0Q1310 -1022 1272 -984Q1200 -910 1159.0 -812.0Q1118 -714 1118 -611Q1118 -536 1146.5 -471.0Q1175 -406 1223.5 -357.0Q1272 -308 1337.5 -280.0Q1403 -252 1478 -252ZM1688 -303Q1758 -348 1797.5 -419.5Q1837 -491 1837 -575Q1837 -620 1820.0 -659.0Q1803 -698 1774.0 -727.5Q1745 -757 1706.0 -774.0Q1667 -791 1622 -791Q1597 -791 1578 -787ZM1406 -1553Q1406 -1526 1411.5 -1499.0Q1417 -1472 1424.5 -1445.5Q1432 -1419 1440.0 -1392.5Q1448 -1366 1453 -1339Q1498 -1379 1524.0 -1432.5Q1550 -1486 1550 -1546Q1550 -1575 1528.5 -1596.0Q1507 -1617 1478 -1617Q1466 -1617 1453.0 -1612.0Q1440 -1607 1429.5 -1598.0Q1419 -1589 1412.5 -1577.5Q1406 -1566 1406 -1553Z" fill="#00bcf2"/></svg>';
	var svg_harp = '<svg xmlns="http://www.w3.org/2000/svg" xmlns:xlink="http://www.w3.org/1999/xlink" xml:space="preserve" viewBox="0 0 128 128"><path d="M93.3 23.6c-6.6 1.3-14.5 7.6-20.6-.6-2.8-3.8-5.6-8.3-9.6-11.7C55.4 4.5 49.2 3 38.7 3.1 18.1 3.4 18 23.4 28.2 27.5l-.9 76.6s-6.6 2.3-5.7 7.6c.5 2.7 1.2 6.7 1.6 8 2.1 8.3 23.5 4.5 26.7.4 3.4-4.4 56.8-71.5 59.2-74.6 6.3-7.8-.1-24.9-15.8-21.9m.3 16.8C92.1 42 45.4 86.3 41.9 89.6c-.1.1-.2 0-.2-.1l-.3-62.9c.6-.2 1.3-.5 1.9-.9 1.1-.7 5.8-.1 8.3 2 2.8 2.4 10.9 9 12.9 10.6 4.9 3.8 14.2 4.5 21.9 1.7 1.7-.6 6.4-2.3 6.4-2.3 1-.5 2.2 1.3.8 2.7" style="fill:#f4ae3b"/><defs><path id="a" d="M93.3 23.6c-6.6 1.3-14.5 7.6-20.6-.6-2.8-3.8-5.6-8.3-9.6-11.7C55.4 4.5 49.2 3 38.7 3.1 18.1 3.4 18 23.4 28.2 27.5l-.9 76.6s-6.6 2.3-5.7 7.6c.5 2.7 1.2 6.7 1.6 8 2.1 8.3 23.5 4.5 26.7.4 3.4-4.4 56.8-71.5 59.2-74.6 6.3-7.8-.1-24.9-15.8-21.9m.3 16.8C92.1 42 45.4 86.3 41.9 89.6c-.1.1-.2 0-.2-.1l-.3-62.9c.6-.2 1.3-.5 1.9-.9 1.1-.7 5.8-.1 8.3 2 2.8 2.4 10.9 9 12.9 10.6 4.9 3.8 14.2 4.5 21.9 1.7 1.7-.6 6.4-2.3 6.4-2.3 1-.5 2.2 1.3.8 2.7"/></defs><clipPath id="b"><use xlink:href="#a" style="overflow:visible"/></clipPath><path d="M41.6 101.8s52.7-56 53.8-57.4c1.2-1.3-1.2-1.6-2.3-.5-1.1 1.2-53.7 53.3-53.7 53.3z" style="clip-path:url(#b);fill:#df7f14"/><defs><path id="c" d="M93.3 23.6c-6.6 1.3-14.5 7.6-20.6-.6-2.8-3.8-5.6-8.3-9.6-11.7C55.4 4.5 49.2 3 38.7 3.1 18.1 3.4 18 23.4 28.2 27.5l-.9 76.6s-6.6 2.3-5.7 7.6c.5 2.7 1.2 6.7 1.6 8 2.1 8.3 23.5 4.5 26.7.4 3.4-4.4 56.8-71.5 59.2-74.6 6.3-7.8-.1-24.9-15.8-21.9m.3 16.8C92.1 42 45.4 86.3 41.9 89.6c-.1.1-.2 0-.2-.1l-.3-62.9c.6-.2 1.3-.5 1.9-.9 1.1-.7 5.8-.1 8.3 2 2.8 2.4 10.9 9 12.9 10.6 4.9 3.8 14.2 4.5 21.9 1.7 1.7-.6 6.4-2.3 6.4-2.3 1-.5 2.2 1.3.8 2.7"/></defs><clipPath id="d"><use xlink:href="#c" style="overflow:visible"/></clipPath><path d="M34 26.7s-.5 76.8-.5 79c0 2.4-3.6 2.1-4.5 1.4-1.2-.8-2 .6-1.1 1.5 4.7 4.3 14 .6 13.9-3.4l-.1-15.4s-.3-61.1-.3-63.2c15.3 19.9 20.7 22.6 51.4 11 3.1-1.2 5-1.4 6.6.6 1.2 1.5.9 3.7-.7 5.6-1.1 1.3-54.8 66.8-56.1 68.4-2 2.6-16.7 6.4-21-.9-2.6-4.5-4.9-1.2-5 .1s-.2 14.4-.2 14.4l44 .3 61.5-85.3s-4.1-9.2-19-16.3c-7.5-3.6-14.7 6.3-24.9 2.6-11.4-4.2-6-23.7-33.8-23.7-5 0-10.2 1.8-13.3 5.2-4.6 5.3-4.8 14.7 3.1 18.1" style="clip-path:url(#d);fill:#ac5810"/><defs><path id="e" d="M93.3 23.6c-6.6 1.3-14.5 7.6-20.6-.6-2.8-3.8-5.6-8.3-9.6-11.7C55.4 4.5 49.2 3 38.7 3.1 18.1 3.4 18 23.4 28.2 27.5l-.9 76.6s-6.6 2.3-5.7 7.6c.5 2.7 1.2 6.7 1.6 8 2.1 8.3 23.5 4.5 26.7.4 3.4-4.4 56.8-71.5 59.2-74.6 6.3-7.8-.1-24.9-15.8-21.9m.3 16.8C92.1 42 45.4 86.3 41.9 89.6c-.1.1-.2 0-.2-.1l-.3-62.9c.6-.2 1.3-.5 1.9-.9 1.1-.7 5.8-.1 8.3 2 2.8 2.4 10.9 9 12.9 10.6 4.9 3.8 14.2 4.5 21.9 1.7 1.7-.6 6.4-2.3 6.4-2.3 1-.5 2.2 1.3.8 2.7"/></defs><clipPath id="f"><use xlink:href="#e" style="overflow:visible"/></clipPath><path d="M46.1 16.8c14.5-1.3 15.8 22.7 35.6 19.3 4-.7 10.2-3 13.2-3.8 2.9-.7 4.6 3.4.8 4.3-4.4 1-25 9.5-26.4 9.6-.9.1-27.9-19.8-27.9-19.8s6.8-1.7 4.7-9.6" style="clip-path:url(#f);fill:#b78759"/><path d="M49 89.7V12.3c0-.9 2-.9 2 0v77.4c0 .8-2 .8-2 0m10.4-8.6V16c0-.9-2-.9-2 0v65.1c0 .9 2 .8 2 0m7.4-7.6V24.6c0-.9-2-.9-2 0v48.9c.1.8 2 .8 2 0m7.7-8.1V30.8c0-.9-2-.9-2 0v34.6c0 .8 2 .8 2 0m8.2-8.3V33.3c0-.9-2-.9-2 0v23.9c0 .8 2 .7 2-.1m7.9-8.4V31.4c0-.9-2-.9-2 0v17.3c0 .8 2 .8 2 0" style="fill:#6ca4ae"/><circle cx="50" cy="11.1" r="2.5" style="fill:#464c50"/><circle cx="58.4" cy="15.3" r="2.4" style="fill:#464c50"/><circle cx="65.9" cy="23.4" r="2.4" style="fill:#464c50"/><circle cx="73.5" cy="30.1" r="2.2" style="fill:#464c50"/><circle cx="81.7" cy="32.2" r="2.1" style="fill:#464c50"/><circle cx="89.6" cy="30.7" r="2.1" style="fill:#464c50"/></svg>';

    function buildPhoneMenu() {
        var menu = OA(document.createElement("div"), {id: "phone-menu"});
        var items = [
            {href: "/", label: "Home", icon: svg_home},
            {label: "Search", icon: svg_search_menu, search: true},
            {href: "/instrument", label: "Instrument", icon: svg_keyboard},
            {href: "/book", label: "Books", icon: svg_books},
            {href: "/song", label: "Songs", icon: svg_songs},
            {href: "/account", label: "Account", icon: svg_account}
        ];
        var i, item, image, label;

        for (i = 0; i < items.length; i++) {
            item = OA(document.createElement(items[i].search ? "div" : "a"), {
                className: "app-bar-item" + (items[i].search ? " search" : "")
            });
            if (items[i].href) item.href = items[i].href;

            image = OA(document.createElement("div"), {
                className: "app-bar-item-image",
                innerHTML: items[i].icon
            });
            label = OA(document.createElement("p"), {innerHTML: items[i].label});
            AC(item, image, label);
            if (items[i].search) item.setAttribute("role", "button");
            AC(menu, item);
        }

        var fullView = OA(document.createElement("div"), {
            id: "FsBtn",
            className: "app-bar-item"
        });
        image = OA(document.createElement("div"), {
            className: "app-bar-item-image",
            innerHTML: svg_full
        });
        label = OA(document.createElement("p"), {innerHTML: "Full View"});
        AC(fullView, image, label);
        fullView.setAttribute("role", "button");
        fullView.onclick = toggleScorikaFullscreen;
        AC(menu, fullView);
        syncFullscreenControls();

        return menu;
    }

    PMenu = buildPhoneMenu();
    
    function entityName(item, language) {
    if (!item) return '';
    var names = item.names && typeof item.names === 'object' ? item.names : {};
    if (language && names[language]) return names[language];
    return item.name || '';
}

function entityThumb(item) {
    if (!item || !item.meta) return '';
    var thumbs = item.meta.tmb;
    if (Array.isArray(thumbs)) return thumbs.length ? thumbs[0] : '';
    return typeof thumbs === 'string' ? thumbs : '';
}

function UARDB(type, ar) {
    if (!SN || typeof type !== 'string' || !type || !Array.isArray(ar)) return [];
    if (!SN[type] || typeof SN[type] !== 'object' || Array.isArray(SN[type])) {
        SN[type] = {};
    } else if (SN[type].id != null) {
        var legacyEntity = SN[type];
        SN[type] = {};
        SN[type][legacyEntity.id] = legacyEntity;
    }
    var ids = [];
    var seen = {};
    ar.forEach(function(item) {
        var id = item && typeof item === 'object' ? item.id : item;
        if (id === undefined || id === null || id === '') return;
        var key = String(id);
        if (!seen[key]) { seen[key] = true; ids.push(id); }
        if (!item || typeof item !== 'object') return;
        var previous = SN[type][id] || {};
        var keepFull = previous.full === true && item.full !== true;
        var merged = keepFull
            ? Object.assign({}, item, previous)
            : Object.assign({}, previous, item);
        SN[type][id] = merged;
    });
    return ids;
}

function UBOK(Q) {
    var input = Q && Q[1];
    if (input && typeof input === 'object') {
        var item = Object.assign({}, input);
        if (item.id == null) return null;
        if (Q[2] === true || item.full === true) item.full = true; else delete item.full;
        if (Array.isArray(item.authors)) item.authors = UARDB('author', item.authors);
        if (Array.isArray(item.songs)) item.songs = UARDB('song', item.songs);
        UARDB('book', [item]);
        return SN.book[item.id];
    }
    var id = input;
    if (id == null) return null;
    if (SN.book && SN.book[id] && SN.book[id].full) return SN.book[id];
    return gjs(['book', id]).then(function() { return SN.book && SN.book[id] ? SN.book[id] : null; });
}

function USNG(Q) {
    var input = Q && Q[1];
    if (input && typeof input === 'object') {
        var item = Object.assign({}, input);
        if (item.id == null) return null;
        if (Q[2] === true || item.full === true) item.full = true; else delete item.full;
        if (Array.isArray(item.authors)) item.authors = UARDB('author', item.authors);
        if (Array.isArray(item.books)) item.books = UARDB('book', item.books);
        UARDB('song', [item]);
        return SN.song[item.id];
    }
    var id = input;
    if (id == null) return null;
    if (SN.song && SN.song[id] && SN.song[id].full) return SN.song[id];
    return gjs(['song', id]).then(function() { return SN.song && SN.song[id] ? SN.song[id] : null; });
}

function UATR(Q) {
    var input = Q && Q[1];
    if (input && typeof input === 'object') {
        var item = Object.assign({}, input);
        if (item.id == null) return null;
        if (Q[2] === true || item.full === true) item.full = true; else delete item.full;
        if (Array.isArray(item.books)) item.books = UARDB('book', item.books);
        if (Array.isArray(item.songs)) item.songs = UARDB('song', item.songs);
        UARDB('author', [item]);
        return SN.author[item.id];
    }
    var id = input;
    if (id == null) return null;
    if (SN.author && SN.author[id] && SN.author[id].full) return SN.author[id];
    return gjs(['author', id]).then(function() { return SN.author && SN.author[id] ? SN.author[id] : null; });
}

function UHOM(Q) {
        const route = Q && Q[0] ? Q[0] : [];
        const type = route[0];
        const key = route[1];
        const page = route[2] == null ? null : Math.max(1, Number(route[2]) || 1);
        const pageSize = route[3] == null ? 20 : Math.max(1, Number(route[3]) || 20);
        const items = Q && Q[1];
        if (!Array.isArray(items) || !type || !key) return [];
        const table = type === 'book' ? 'book' : type === 'song' ? 'song' : type === 'author' ? 'author' : null;
        if (!table) return [];

        const hasMore = page !== null && items.length > pageSize;
        const pageItems = hasMore ? items.slice(0, pageSize) : items;
        const ids = [];
        pageItems.forEach(function(item) {
            if (!item || item.id == null) return;
            if (table === 'book') UBOK(['book', item]);
            else if (table === 'song') USNG(['song', item]);
            else if (table === 'author') UATR(['author', item]);
            ids.push(item.id);
        });
        const uniqueIds = Array.from(new Set(ids.map(String))).map(function(id) {
            return ids.find(function(value) { return String(value) === id; });
        });

        if (key === 'resq' && page !== null) {
            const listKey = key + '_' + table;
            const previous = page === 1 || !Array.isArray(SN[listKey]) ? [] : SN[listKey];
            const merged = previous.concat(uniqueIds);
            SN[listKey] = Array.from(new Map(merged.map(function(id) {
                return [String(id), id];
            })).values());
            SN['_' + table + 'LibraryPage'] = page;
            SN['_' + table + 'LibraryHasMore'] = hasMore;
            SN['_' + table + 'LibraryLoaded'] = true;
        } else {
            SN[key + '_' + table] = uniqueIds;
        }

        if (key !== 'resq') buildAllTops();
        return SN[key + '_' + table];
    }

    function gjs(U, done) {
        const promise = new Promise(function(resolve, reject) {
            if (!Array.isArray(U) || U.length < 2) { reject(new Error('Invalid gjs args')); return; }
            const type = String(U[0]);
            const key = String(U[1]);
            let url = '/' + encodeURIComponent(type) + '/' + encodeURIComponent(key) + '?_qjs=ep';
            if (U[2] != null) {
                url += '&page=' + encodeURIComponent(U[2]) + '&per_page=' + encodeURIComponent(U[3] || 20);
            }
            if (type === 'search' && U[4]) {
                url += '&category=' + encodeURIComponent(U[4]);
            }
            getJSON(url, function(err, jd) {
                if (err) { reject(err); return; }
                if (!jd || (typeof jd === 'object' && !Array.isArray(jd) && jd.error)) {
                    reject(new Error(jd && jd.error ? jd.error : 'NOT_FOUND'));
                    return;
                }
                if (type === 'search') {
                    const payload = jd && typeof jd === 'object' && !Array.isArray(jd) ? jd : {};
                    const sameQuery = SN.search && SN.search.q === (payload.q || key);
                    const searchData = sameQuery
                        ? SN.search
                        : { q: payload.q || key, songs: [], books: [], authors: [], pagination: {} };
                    ['songs', 'books', 'authors'].forEach(function(category) {
                        const incoming = Array.isArray(payload[category]) ? payload[category] : [];
                        const storedItems = incoming.map(function(item) {
                            if (!item) return null;
                            if (category === 'songs') return USNG(['song', item]);
                            if (category === 'books') return UBOK(['book', item]);
                            return UATR(['author', item]);
                        }).filter(Boolean);
                        if (U[4] === category) {
                            const merged = (searchData[category] || []).concat(storedItems);
                            const seen = {};
                            searchData[category] = merged.filter(function(item) {
                                const id = String(item.id);
                                if (seen[id]) return false;
                                seen[id] = true;
                                return true;
                            });
                        } else if (!U[4]) {
                            searchData[category] = storedItems;
                        }
                    });
                    searchData.pagination = Object.assign({}, searchData.pagination || {}, payload.pagination || {});
                    searchData.q = payload.q || key;
                    SN.search = searchData;
                    resolve(SN.search);
                    return;
                }
                if (Array.isArray(jd)) {
                    resolve(UHOM([U, jd]));
                    return;
                }
                if (typeof jd !== 'object') { reject(new Error('Invalid API response')); return; }
                const entity = jd[type] || null;
                if (!entity) { reject(new Error('Missing ' + type + ' payload')); return; }
                let stored = null;
                if (type === 'book') stored = UBOK(['book', entity, true]);
                else if (type === 'song') stored = USNG(['song', entity, true]);
                else if (type === 'author') stored = UATR(['author', entity, true]);
                else { SN[type] = entity; stored = entity; }
                resolve(stored);
            });
        });
        if (typeof done === 'function') {
            promise.then(function(data) { done(null, data); }, function(err) { done(err); });
            return promise;
        }
        return promise;
    }

    function findById(arr, id) {
        if (!arr) return null;
        if (!Array.isArray(arr)) return arr[id] || null;
        for (var i = 0; i < arr.length; i++) {
            if (String(arr[i].id) === String(id)) return arr[i];
        }
        return null;
    }

    function isFullEntity(obj, type) {
        if (!obj) return false;
        return obj.full === true;
    }

    function mergeEntity(oldObj, newObj) {
        if (!oldObj) return newObj;
        if (!newObj) return oldObj;
        return Object.assign({}, oldObj, newObj);
    }

    function getRouteContext(LPS) {
        switch (LPS[1]) {
            case 'book':
            case 'song':
            case 'author':
            case 'instrument':
            case 'account':
            case 'favorites':
            case 'info':
            case 'search':
            case 'verify':
            case 'reset':
            case 'link-email':
                return { type: LPS[1] };
            default:
                return null;
        }
    }

    function getFromCache(id, ctx) {
        return ctx && SN[ctx.type] ? SN[ctx.type][id] || null : null;
    }

    function loadEntityPage(type, page) {
        const loadingKey = '_' + type + 'LibraryLoading';
        if (SN[loadingKey]) return SN[loadingKey];
        SN[loadingKey] = gjs([type, 'resq', page, LIST_PAGE_SIZE]).then(function(result) {
            SN[loadingKey] = null;
            return result;
        }, function(error) {
            SN[loadingKey] = null;
            throw error;
        });
        return SN[loadingKey];
    }

    function ensureEntityLibrary(type) {
        const pageKey = '_' + type + 'LibraryPage';
        if (Number(SN[pageKey]) >= 1) return Promise.resolve(getEntityList(type));
        return loadEntityPage(type, 1);
    }

    async function renderByRoute(type, ID, tab) {
        switch (type) {
            case 'book': CRBP(ID); break;
            case 'song': await CRSP(ID); break;
            case 'author': CRAP(ID); break;
            case 'search': await CRSR(ID, tab); break;
            case 'account': CRAC(); break;
            case 'favorites': await CRFavoriteLanding(ID); break;
            case 'verify': CRVerifyEmail(ID); break;
            case 'reset': CRReset(ID); break;
            case 'link-email': CRLinkEmail(ID); break;
            default: CRNF();
        }
        ADE();
        lazyLoad();
    }

    function isValidNumericId(id) {
        return id !== undefined && id !== null && id !== '' && !isNaN(Number(id));
    }

    let chpSequence = 0;

    async function chp(u) {
        const navigationId = ++chpSequence;

        // -------- Device layout --------
        SN.Portrait = !!(
            HMAPI.deviceInfo &&
            HMAPI.deviceInfo.type === 'mobile' &&
            HMAPI.deviceInfo.orientation === 'portrait'
        );

        // -------- Browser history --------
        if (u) {
            history.pushState({ url: u }, '', u);
        }

        // -------- Navigation state --------
        updateCRNBActive();
        updateCRABActive();

        const pathParts = window.location.pathname.split('/');
        const routeId = pathParts[2] || '';
        const route = getRouteContext(pathParts);

        // Stop the previous score before its DOM and tracks are replaced.
        const activeScore = MCTR.querySelector('.v-staff');

        if (activeScore) {
            HMAPI.Transport.stop();
            if (HMAPI.Scheduler) HMAPI.Scheduler.reset();
            if (HMAPI.Transport.clearLoop) HMAPI.Transport.clearLoop();

            HMAPI.stopAllNotes();
        }

        MCTR.innerHTML = '';

        // -------- Home --------
        if (!pathParts[1]) {
            CRHP();
            ADE();
            lazyLoad();
            return;
        }

        // -------- Favorite landing route --------
        if (route.type === 'favorites') {
            await renderByRoute('favorites', routeId);
            if (navigationId !== chpSequence) return;
            ADE(); lazyLoad(); return;
        }

        // -------- Unified search route --------
        if (route.type === 'search') {
            const query = routeId ? decodeURIComponent(routeId) : '';
            await renderByRoute('search', query, pathParts[3] || 'result');
            if (navigationId !== chpSequence) return;
            ADE(); lazyLoad(); return;
        }
        if (route.type === 'verify' || route.type === 'reset' || route.type === 'link-email') {
            await renderByRoute(route.type, routeId ? decodeURIComponent(routeId) : '');
            if (navigationId !== chpSequence) return;
            ADE(); lazyLoad(); return;
        }

        // -------- Unknown route --------
        if (!route) {
            CRNF();
            ADE();
            lazyLoad();
            return;
        }

        // -------- Library/list route --------
        if (!routeId) {
            if (route.type === 'book' || route.type === 'song' || route.type === 'author') {
                try {
                    await ensureEntityLibrary(route.type);
                } catch (error) {
                    // Render the local empty state when the library endpoint is unavailable.
                }
            }
            await renderByRoute(route.type);
            return;
        }

        // -------- Local cache --------
        const cachedEntity = getFromCache(routeId, route);

        if (cachedEntity && isFullEntity(cachedEntity, route.type)) {
            await renderByRoute(route.type, routeId);
            return;
        }

        // -------- Remote detail --------
        try {
            await gjs([route.type, routeId]);

            // A newer navigation may have started while this request was pending.
            if (navigationId !== chpSequence) return;

            const entity = SN[route.type] && SN[route.type][routeId];
            if (!entity) {
                throw new Error('NOT_FOUND');
            }

            await renderByRoute(route.type, routeId);
            if (navigationId !== chpSequence) return;
        } catch (error) {
            // Ignore failures from an obsolete route request.
            if (navigationId !== chpSequence) return;

            MCTR.innerHTML = '';
            CRNF();
            ADE();
        }
    }

        /* 
        function CHHD(q){
            var thumb;
            if(q=='a'){
                document.title = SN.artist.name+(entityName(SN.artist, 'fa')?' | '+entityName(SN.artist, 'fa'):'');
                thumb = entityThumb(SN.artist)
            } else if(q=='s'){
                document.title = SN.song.name+' By '+SN.song.artist+(entityName(SN.song, 'fa')?' | '+'آهنگ '+entityName(SN.song, 'fa'):'');
                thumb = entityThumb(SN.song)
            }
    
            var oldLink = document.querySelector('link[as="image"]');
            var newLink = document.createElement('link');
            oldLink.href = UT+thumb+'.jpg';
            oldLink.as = 'image';
            // oldLink.parentNode.replaceChild(newLink, oldLink);
            }
        }
    */     
    window.addEventListener('popstate', function () {
        chp();
    });
 
    function CRHP(){
        // Home and song pages share the same settings sheet and content mount.
        applyScorikaSettingsPage("home");
        TSetting.classList.add("synth-settings-panel");
        TSetting.style.display = "";
        if (InsList) InsList.style.display = "none";
        var homeSynthClose = TSetting.querySelector(".synth-settings-close");
        var homeSettingsFooter = document.getElementById("topBarSettingsFooter");
        function syncHomeSettingsClosePlacement() {
            var portraitMode = window.matchMedia("(orientation: portrait) and (max-width: 767px) and (pointer: coarse)").matches;
            var homeSettingsHeader = document.querySelector("#topBarSettingsPanel .top-bar-settings-header");
            if (homeSynthClose) {
                if (portraitMode && homeSettingsFooter) {
                    homeSettingsFooter.appendChild(homeSynthClose);
                    homeSynthClose.textContent = "Close";
                    homeSynthClose.style.display = "";
                } else if (homeSettingsHeader) {
                    homeSettingsHeader.appendChild(homeSynthClose);
                    homeSynthClose.textContent = "✕";
                    homeSynthClose.style.display = "";
                }
            }
        }
        syncHomeSettingsClosePlacement();
        var homeSettingsPortraitQuery = window.matchMedia("(orientation: portrait) and (max-width: 767px) and (pointer: coarse)");
        if (homeSettingsPortraitQuery.addEventListener) homeSettingsPortraitQuery.addEventListener("change", syncHomeSettingsClosePlacement);
        else if (homeSettingsPortraitQuery.addListener) homeSettingsPortraitQuery.addListener(syncHomeSettingsClosePlacement);
        if (homeSynthClose) homeSynthClose.onclick = function() {
            if (window.HMCloseSettingsSheet) window.HMCloseSettingsSheet();
        };

        MCNT = OA(document.createElement("div"), {className: "content"});
        AC(MCTR,MCNT);
        var dsk = OA(document.createElement("div"), {className: "desk-home", id:"desk-home"});
        AC(MCNT,dsk);
        
        var lmn = OA(document.createElement("div"), {className: "left-menu home-menu"});
        var mnu = OA(document.createElement("button"), {className: "arrow-btn open-toast", id: "MenuBtn", innerHTML: "☰"});
        mnu.setAttribute("data-target","toastMenu");
        var src = OA(document.createElement("button"), {className: "arrow-btn",innerHTML: svg_search});
        var bok = OA(document.createElement("button"), {className: "arrow-btn",innerHTML: "📚"});
        var sng = OA(document.createElement("button"), {className: "arrow-btn",innerHTML: "🎵"});
        var fsc = OA(document.createElement("button"), {className: "arrow-btn", id: "fsBtn",innerHTML: "⛶", title: "Fullscreen", "aria-label": "Fullscreen"});
        AC(lmn,mnu,src,bok,sng,fsc);
        fsc.onclick = toggleScorikaFullscreen;
        syncFullscreenControls();
        AC(dsk, lmn); 

        var cnt = OA(document.createElement("div"), {className: "rigth-content"});
        AC(dsk, cnt);
        
        var dlg = OA(document.createElement("div"), {className: "top-logo"});
        var lgo = OA(document.createElement("img"), {className: "logo", src:Logo});
        AC(dlg, lgo);
        AC(cnt, dlg);
        AC(cnt, hmCreateFavoriteShortcuts('home-desktop'));

        CRCS((SN.top_book || []).map(function(id) { return SN.book[id]; }).filter(Boolean),null,HB,cnt);

        var xpn = OA(document.createElement("div"), {className: "b-piano x-piano-vis", id:"PianoLayer"});
        AC(xpn,PIANO);
        AC(cnt,xpn);
        
        var tsm = OA(document.createElement("div"), {className: "toast-layer", id:"toastMenu"});
        AC(tsm,PMenu);
        AC(cnt,tsm);
        
        
        src.onclick = function (e) {
            e.preventDefault();
            CRPS.open();
        };
        
        fsc.onclick = function () {
            if (isFullscreen()) {
                exitFullscreen();
            } else {
                enterFullscreen();
            }
        };
        
        // ------- content phone ------------
        var MHP = OA(document.createElement("div"), {className: "phone-home", id:"phone-home"});
        var ch2 = OA(document.createElement("h2"), {innerHTML:"Enjoy The Music"});
        AC(MCNT,MHP);
        AC(MHP,ch2,CPIANO,InsNav,SlidOct,hmCreateFavoriteShortcuts('home-mobile'));
        
        
        
        
        ToastManager();
    }

    function activateSongSearch(src) {
        src.focus();
        src.select && src.select();
    }
    
    function normalizeText(str) {
        if (!str) return '';
    
        return String(str)
            .toLowerCase()
            .replace(/[ي]/g, 'ی')
            .replace(/[ك]/g, 'ک')
            .replace(/\u200c/g, ' ')
            .replace(/[^\w\u0600-\u06FF ]+/g, ' ')
            .replace(/\s+/g, ' ')
            .trim();
    }
    
    function matchQuery(text, q) {
        if (!text) return false;
    
        var normText = normalizeText(text);
        var normQ = normalizeText(q);
    
        if (normText.indexOf(normQ) === 0) return true;
    
        var parts = normText.split(' ');
        var i;
        for (i = 0; i < parts.length; i++) {
            if (parts[i].indexOf(normQ) === 0) {
                return true;
            }
        }
    
        if (normText.indexOf(normQ) !== -1) return true;
    
        return false;
    }

    function filterSongsByQuery(songs, q) {
        if (!q) return songs;
    
        var result = [];
        var i, s;
    
        for (i = 0; i < songs.length; i++) {
            s = songs[i];
    
            if (
                matchQuery(s.name, q) ||
                matchQuery(entityName(s, 'fa'), q)
            ) {
                result.push(s);
            }
        }
    
        return result;
    }

    function bindSongSearch(src, arr, listContainer) {
        src.addEventListener('input', function () {
            var q = src.value.trim();
            var currentSongs = getPagedEntityList('song');
            var filtered = q ? filterSongsByQuery(currentSongs, q) : sortSongsByName(currentSongs);

            if (q) renderSongList(filtered, listContainer);
            else renderPaginatedList('song', listContainer, renderSongList, filtered);
        });
    }

    function renderSongList(song_list,dir){
        dir.innerHTML = '';
        var i;
        for (i = 0; i < song_list.length; i++) {
            var es = song_list[i];
            es.song_url = es.song_url ;
            var els = OA(document.createElement("a"), {className: "list-item",href: HS+es.id+'/'+es.url});
            var ela = OA(document.createElement("div"), {className: "item-inner"});
            var et1 = OA(document.createElement("div"), {className: "title1",innerHTML: es.name});
            var et2 = OA(document.createElement("div"), {className: "title2",innerHTML: entityName(es, 'fa')});
            AC(ela,et1,et2);
            AC(els,ela);
            AC(dir,els);
    
        }
        ADE();
    }

    function scrollSongList(container, dir) {
        var step = 70; 
        container.scrollTop += dir * step;
    }
    
    function renderBookList(Arr_list,dir){
        dir.innerHTML = '';
        var i;
        for (i = 0; i < Arr_list.length; i++) {
            var e = Arr_list[i];
            e.song_url = e.song_url ;
            var els = OA(document.createElement("a"), {className: "list-item book-item",href: HB+e.id+'/'+e.url});
            var ela = OA(document.createElement("div"), {className: "item-inner list-inner"});
            var art = OA(document.createElement("div"), {className: "artwork"});
            
            var dth = OA(document.createElement("div"), {className: "thumb-book"});
            var epc = OA(document.createElement("img"), {className: "lazy"});
            epc.setAttribute("data-src", HT + entityThumb(e));
            AC(dth, epc);
            AC(art, dth);
            AC(ela,art);
            var tex = OA(document.createElement("div"), {className: "texts"});
            var et1 = OA(document.createElement("div"), {className: "title1",innerHTML: e.name});
            var et2 = OA(document.createElement("div"), {className: "title2",innerHTML: entityName(e, 'fa')});
            AC(tex,et1,et2);
            AC(ela,tex);
            AC(els,ela);
            AC(dir,els);
    
        }
        ADE();
    }
    
    // ========================
    // fullscreen
    // ========================

    function isFullscreen() {
        return document.fullscreenElement ||
               document.webkitFullscreenElement ||
               document.mozFullScreenElement ||
               document.msFullscreenElement;
    }

    function enterFullscreen() {
        var el = document.documentElement;

        if (el.requestFullscreen) el.requestFullscreen();
        else if (el.webkitRequestFullscreen) el.webkitRequestFullscreen();
        else if (el.mozRequestFullScreen) el.mozRequestFullScreen();
        else if (el.msRequestFullscreen) el.msRequestFullscreen();
    }

    function exitFullscreen() {
        if (document.exitFullscreen) document.exitFullscreen();
        else if (document.webkitExitFullscreen) document.webkitExitFullscreen();
        else if (document.mozCancelFullScreen) document.mozCancelFullScreen();
        else if (document.msExitFullscreen) document.msExitFullscreen();
    }

    function syncFullscreenControls() {
        var active = !!isFullscreen();
        var icon = active ? svg_exit_full : svg_full;
        var label = active ? "Exit Fullscreen" : "Fullscreen";
        var controls = document.querySelectorAll("#FsBtn, #appbar-player-fullscreen, #fsBtn");
        for (var i = 0; i < controls.length; i++) {
            var control = controls[i];
            var image = control.querySelector(".app-bar-item-image");
            var text = control.querySelector("p");
            if (control.id === "FsBtn" && image) {
                image.innerHTML = active
                    ? '<span class="fullscreen-exit-glyph" aria-hidden="true"><span>⌜</span><span>⌝</span><span>⌞</span><span>⌟</span></span>'
                    : "⛶";
            } else if (image) {
                image.innerHTML = icon;
            } else {
                control.innerHTML = icon;
            }
            if (text) text.textContent = active ? "Exit Fullscreen" : (control.id === "FsBtn" ? "Full View" : label);
            control.setAttribute("aria-label", label);
            control.setAttribute("title", label);
        }
    }

    function toggleScorikaFullscreen() {
        if (isFullscreen()) exitFullscreen();
        else enterFullscreen();
    }

    (function bindFullscreenStateEvents() {
        var events = ["fullscreenchange", "webkitfullscreenchange", "mozfullscreenchange", "MSFullscreenChange"];
        for (var i = 0; i < events.length; i++) {
            document.addEventListener(events[i], syncFullscreenControls);
        }
    })();
    
    // ========================
    // smartBack
    // ========================    
    
    function smartBack(fallbackUrl = '/') {
        // 1️⃣ اگه toast بازه، فقط اونو ببند
        var openToasts = document.querySelectorAll('.toast-layer.show');
        if (openToasts.length) {
            openToasts.forEach(t => t.classList.remove('show'));
            return;
        }
    
        // 2️⃣ اگه history داریم، back مرورگر
        if (window.history.length > 1) {
            window.history.back();
            return;
        }
    
        // 3️⃣ fallback (مثلاً صفحه اصلی)
        window.location.href = fallbackUrl;
    }
    
    (function initTopBar() {
        var back = document.getElementById('topBarBack');
        var settings = document.getElementById('topBarSettings');
        var backdrop = document.getElementById('topBarSettingsPanel');
        var sheet = backdrop && backdrop.querySelector('.top-bar-settings-sheet');
        var closeTimer = null;
        if (!back || !settings || !backdrop || !sheet) return;

        back.innerHTML = svg_back_chevron;
        settings.innerHTML = svg_settings;

        var settingsHeader = backdrop.querySelector(".top-bar-settings-header");
        var instrumentBack = document.createElement("button");
        instrumentBack.type = "button";
        instrumentBack.className = "top-bar-action top-bar-settings-back";
        instrumentBack.id = "topBarInstrumentBack";
        instrumentBack.setAttribute("aria-label", "Back");
        instrumentBack.title = "Back";
        instrumentBack.innerHTML = svg_back_chevron;
        instrumentBack.hidden = true;
        if (settingsHeader) settingsHeader.appendChild(instrumentBack);
        var instrumentReturnToSettings = true;

        function closeSettings() {
            if (backdrop.hidden || backdrop.classList.contains('is-closing')) return;
            backdrop.classList.add('is-closing');
            backdrop.classList.remove('is-open');
            settings.setAttribute('aria-expanded', 'false');
            document.body.classList.remove('top-bar-settings-open');
            if (closeTimer) window.clearTimeout(closeTimer);
            closeTimer = window.setTimeout(finishClose, 340);
        }

        function finishClose() {
            backdrop.hidden = true;
            backdrop.classList.remove('is-closing', 'is-open');
            if (closeTimer) window.clearTimeout(closeTimer);
            closeTimer = null;
        }

        function openSettings(showInstruments) {
            if (closeTimer) window.clearTimeout(closeTimer);
            closeTimer = null;
            backdrop.hidden = false;
            backdrop.classList.remove('is-closing');
            settings.setAttribute('aria-expanded', 'true');
            document.body.classList.add('top-bar-settings-open');
            if (typeof window.HMShowInstrumentSettings === 'function') {
                window.HMShowInstrumentSettings(!!showInstruments);
            } else if (typeof InsList !== "undefined" && InsList) {
                InsList.style.display = showInstruments ? "" : "none";
                if (TSetting) TSetting.style.display = showInstruments ? "none" : "";
            }
            instrumentBack.hidden = !(showInstruments && instrumentReturnToSettings);
            window.requestAnimationFrame(function() {
                backdrop.classList.add('is-open');
            });
        }

        window.HMOpenSettingsSheet = openSettings;
        window.HMCloseSettingsSheet = closeSettings;
        window.HMOpenInstrumentPanel = function(options) {
            options = options || {};
            instrumentReturnToSettings = options.returnToSettings === true;
            openSettings(true);
        };
        window.HMSetInstrumentPanelReturn = function(returnToSettings) {
            instrumentReturnToSettings = returnToSettings === true;
        };
        instrumentBack.addEventListener("click", function() {
            instrumentBack.hidden = true;
            if (instrumentReturnToSettings && typeof window.HMShowInstrumentSettings === "function") {
                window.HMShowInstrumentSettings(false);
            } else {
                closeSettings();
            }
        });

        back.addEventListener('click', function() {
            smartBack('/');
        });

        settings.addEventListener('click', function() {
            if (backdrop.hidden || backdrop.classList.contains('is-closing')) {
                openSettings(false);
            } else {
                closeSettings();
            }
        });


        backdrop.addEventListener('click', function(event) {
            if (event.target === backdrop) closeSettings();
        });

        sheet.addEventListener('transitionend', function(event) {
            if (event.target === sheet && backdrop.classList.contains('is-closing')) finishClose();
        });

        document.addEventListener('keydown', function(event) {
            if (event.key === 'Escape' && !backdrop.hidden) closeSettings();
        });

        backdrop.addEventListener('click', function(event) {
            var option = event.target.closest('[data-language]');
            if (!option || !backdrop.contains(option)) return;
            backdrop.querySelectorAll('[data-language]').forEach(function(item) {
                var selected = item === option;
                item.classList.toggle('is-selected', selected);
                item.setAttribute('aria-pressed', selected ? 'true' : 'false');
            });
        });
    })();

    // ===== TOAST MANAGER =====
    function ToastManager(){
        var toastLayers = document.querySelectorAll('.toast-layer');
        function closeOtherToasts(exceptToast){ toastLayers.forEach(t=>{ if(t!==exceptToast) t.classList.remove('show'); }); }
        var openButtons = document.querySelectorAll('[data-target]');
        openButtons.forEach(btn=>{
            btn.onclick=function(){
                var targetId = btn.getAttribute('data-target');
                var targetToast = document.getElementById(targetId);
                targetToast.classList.toggle('show');
                closeOtherToasts(targetToast);
            }
        });
        
        document.querySelectorAll('.toast-close').forEach(btn=>{
            btn.onclick = function(){
                var toast = btn.closest('.toast-layer');
                if(toast) toast.classList.remove('show');
            };
        });
        
        var ref = document.getElementById('refreshBtn');
            if(ref){ref.onclick = function(){
                location.reload(true);
            };
        }
    }
    
    // ===== LARGE PIANO NOTE COLOR SETTINGS =====
    function initPianoNoteColors() {
        var keyColorsToggle = document.getElementById("pianoNoteColorsToggle");
        var activeColorsToggle = document.getElementById("pianoActiveColorsToggle");

        function bindColorToggle(toggle, storageKey, bodyAttribute) {
            if (!toggle) return;

            var enabled = false;
            try {
                enabled = window.localStorage.getItem(storageKey) === "on";
            } catch (error) {}

            function apply(value) {
                enabled = !!value;
                document.body.setAttribute(bodyAttribute, enabled ? "on" : "off");
                toggle.checked = enabled;
                toggle.setAttribute("aria-checked", enabled ? "true" : "false");
                try {
                    window.localStorage.setItem(storageKey, enabled ? "on" : "off");
                } catch (error) {}
            }

            toggle.addEventListener("change", function() {
                apply(toggle.checked);
            });
            apply(enabled);
        }

        bindColorToggle(keyColorsToggle, "scorika_piano_note_colors", "data-piano-key-colors");
        bindColorToggle(activeColorsToggle, "scorika_piano_active_colors", "data-piano-active-colors");
    }

    // ===== PIANO ROLL OCTAVE RANGE =====
    function initPianoOctaveRange(scoreModel) {
        var piano = document.getElementById("Piano");
        if (!piano) return;

        var octaveNodes = Array.prototype.slice.call(
            piano.querySelectorAll(".piano-octave[data-octave]")
        );
        if (!octaveNodes.length) return;

        var minAvailable = 0;
        var maxAvailable = 8;
        var minUsed = 0;
        var maxUsed = 8;
        var foundPitch = false;

        if (scoreModel && Array.isArray(scoreModel.parts)) {
            scoreModel.parts.forEach(function(part) {
                (part.measures || []).forEach(function(measure) {
                    (measure.events || []).forEach(function(event) {
                        var octave = event && event.pitch
                            ? Number(event.pitch.octave)
                            : NaN;
                        if (!isFinite(octave)) return;
                        octave = Math.max(minAvailable, Math.min(maxAvailable, Math.floor(octave)));
                        if (!foundPitch) {
                            minUsed = octave;
                            maxUsed = octave;
                            foundPitch = true;
                        } else {
                            minUsed = Math.min(minUsed, octave);
                            maxUsed = Math.max(maxUsed, octave);
                        }
                    });
                });
            });
        }

        if (!foundPitch) {
            minUsed = minAvailable;
            maxUsed = maxAvailable;
        }

        var start = minAvailable;
        var end = maxAvailable;
        var manuallyAdjusted = false;
        var countOutput = document.getElementById("pianoOctaveCount");
        var controls = [
            { id: "pianoOctaveStartDown", action: function() { start = Math.max(minAvailable, start - 1); } },
            { id: "pianoOctaveStartUp", action: function() { start = Math.min(end, start + 1); } },
            { id: "pianoOctaveEndDown", action: function() { end = Math.max(start, end - 1); } },
            { id: "pianoOctaveEndUp", action: function() { end = Math.min(maxAvailable, end + 1); } }
        ];

        function applyRange() {
            octaveNodes.forEach(function(node) {
                var octave = Number(node.getAttribute("data-octave"));
                node.style.display = octave >= start && octave <= end ? "" : "none";
            });
            if (countOutput) countOutput.textContent = String(end - start + 1);
            controls.forEach(function(control) {
                var button = document.getElementById(control.id);
                if (!button) return;
                button.disabled =
                    (control.id === "pianoOctaveStartDown" && start <= minAvailable) ||
                    (control.id === "pianoOctaveStartUp" && start >= end) ||
                    (control.id === "pianoOctaveEndDown" && end <= start) ||
                    (control.id === "pianoOctaveEndUp" && end >= maxAvailable);
            });
            piano.setAttribute("data-visible-octave-start", String(start));
            piano.setAttribute("data-visible-octave-end", String(end));
        }

        function useResponsiveDefault() {
            var compact = window.matchMedia("(max-width: 767px) and (pointer: coarse)").matches;
            start = compact ? minUsed : minAvailable;
            end = compact ? maxUsed : maxAvailable;
            applyRange();
        }

        controls.forEach(function(control) {
            var button = document.getElementById(control.id);
            if (!button) return;
            button.addEventListener("click", function() {
                manuallyAdjusted = true;
                control.action();
                applyRange();
            });
        });

        useResponsiveDefault();

        var lastCompact = window.matchMedia("(max-width: 767px) and (pointer: coarse)");
        var onViewportChange = function() {
            if (manuallyAdjusted) return;
            useResponsiveDefault();
        };
        if (lastCompact.addEventListener) {
            lastCompact.addEventListener("change", onViewportChange);
        } else if (lastCompact.addListener) {
            lastCompact.addListener(onViewportChange);
        }
    }

    // ===== TOGGLE UI (STAFF / PIANO / TRACKS) =====
    function CHVW(){
        
        var uiState = { piano:true, tracks:false,tracksDesk:true, staff:true };
        var pianoVisibilityToggle = document.getElementById('pianoVisibilityToggle');

        function applyEditorUI() {
            var cnt = document.querySelector('.content.song-page');
            if (cnt) {
                cnt.classList.toggle('show-tracks', uiState.tracks);
                cnt.classList.toggle('hide-piano', !uiState.piano);
                cnt.classList.toggle('hide-staff', !uiState.staff);
                cnt.classList.toggle('hide-tracks',!uiState.tracksDesk);
            }

            // Keep the settings switch and the side-menu button on one shared state.
            if (pianoVisibilityToggle) {
                pianoVisibilityToggle.checked = uiState.piano;
                pianoVisibilityToggle.setAttribute('aria-checked', uiState.piano ? 'true' : 'false');
            }
        }

        if (pianoVisibilityToggle) {
            pianoVisibilityToggle.addEventListener('change', function() {
                uiState.piano = pianoVisibilityToggle.checked;
                applyEditorUI();
            });
            pianoVisibilityToggle.checked = uiState.piano;
            pianoVisibilityToggle.setAttribute('aria-checked', 'true');
        }

        document.querySelector('#StaffBtn').onclick = function() { uiState.staff=!uiState.staff; applyEditorUI(); };
        document.querySelector('#PianoBtn').onclick = function() { uiState.piano=!uiState.piano; applyEditorUI(); };
        document.querySelector('#TrackBarBtn').onclick = function() { uiState.tracksDesk=!uiState.tracksDesk;applyEditorUI();  };
        document.querySelector('#TrackBarShow').onclick = function() { uiState.tracks=!uiState.tracks; applyEditorUI(); };
    }

    
    function CRPage(e, config){

        MCNT = OA(document.createElement("div"), {className: "content"});
        AC(MCTR, MCNT);

        var cnt = OA(document.createElement("div"), {className: "content m-top-6"});
       
        AC(MCNT, cnt);
    
        if (config.image && entityThumb(e)) {
            AC(cnt, OA(document.createElement("img"), {
                src: HT + entityThumb(e),
                className: "main-thumb"
            }));
        }
    
        if (config.title && e.name) {
            AC(cnt, OA(document.createElement("h1"), {
                innerHTML: e.name
            }));
        }
        
    
    }
    
    const LIST_PAGE_SIZE = 20;

    function isScrollPagingEnabled() { return hmReadSettings().scrollPaging === true; }

    function requestNextListPage(type, container, renderer, button) {
        if (!container || container._pagingRequest) return;
        const hasMore = SN['_' + type + 'LibraryHasMore'] === true;
        if (!hasMore) {
            if (button && button.parentNode) button.parentNode.removeChild(button);
            return;
        }
        const nextPage = (Number(SN['_' + type + 'LibraryPage']) || 1) + 1;
        if (button) {
            button.disabled = true;
            button.innerHTML = 'Loading...';
        }
        container._pagingRequest = loadEntityPage(type, nextPage).then(function() {
            const items = getPagedEntityList(type);
            const displayItems = type === 'song' ? sortSongsByName(items) : items;
            renderPaginatedList(type, container, renderer, displayItems);
        }).catch(function(error) {
            console.error('Unable to load the next ' + type + ' page:', error);
            if (button) {
                button.disabled = false;
                button.innerHTML = 'Retry';
            }
        }).then(function() {
            container._pagingRequest = null;
        });
    }

    function renderPaginatedList(type, container, renderer, items) {
        if (!container) return;
        renderer(items || [], container);
        container._pagingType = type;
        container._pagingRenderer = renderer;

        if (!container._pagingScrollBound) {
            container._pagingScrollBound = true;
            container.addEventListener('scroll', function() {
                if (!isScrollPagingEnabled() || container._pagingRequest) return;
                if (container.scrollTop + container.clientHeight >= container.scrollHeight - 80) {
                    const button = container.querySelector('.paging-button');
                    requestNextListPage(container._pagingType, container, container._pagingRenderer, button);
                }
            });
        }

        if (SN['_' + type + 'LibraryHasMore'] !== true) return;
        const button = OA(document.createElement('button'), {
            className: 'paging-button',
            type: 'button',
            innerHTML: 'Load more'
        });
        button.addEventListener('click', function() {
            requestNextListPage(type, container, renderer, button);
        });
        container.appendChild(button);
    }

    function CRBP(ID){
        // book page
        var MCNT = OA(document.createElement("div"), {className: "content"});
        AC(MCTR, MCNT);
        var lmn = OA(document.createElement("div"), {className: "left-menu book-page-menu"});
        var arl = OA(document.createElement("button"), {className: "arrow-btn",innerHTML: svg_arl});
        var mnu = OA(document.createElement("button"), {className: "arrow-btn", id: "MenuBtn", innerHTML: "☰"});
        mnu.setAttribute("data-target","toastMenu");
        var aru = OA(document.createElement("button"), {className: "arrow-btn",innerHTML: svg_aru});
        var ard = OA(document.createElement("button"), {className: "arrow-btn",innerHTML: svg_ard});
        var fsc = OA(document.createElement("button"), {className: "arrow-btn", id: "fsBtn",innerHTML: svg_full, title: "Fullscreen", "aria-label": "Fullscreen"});

        AC(lmn,arl,mnu,aru,ard,fsc);
        fsc.onclick = toggleScorikaFullscreen;
        syncFullscreenControls();
        AC(MCNT, lmn);
        
        var rct = OA(document.createElement("div"), {className: "rigth-content"});
        AC(MCNT, rct);
            
        if (ID){   
            var e = SN.book && SN.book[ID];

            var lef = OA(document.createElement("div"), {className: "left-box"});
            if (e && e.songs && e.songs.length){
                var song_list = sortSongsByName(e.songs.map(function(id) { return SN.song[id]; }).filter(Boolean));
                
                var sct = OA(document.createElement("div"), {className: "sreach-container"});
                var src = OA(document.createElement("input"), {className: "search-input",type: "text",placeholder: "Search"});

                AC(sct,src);
                AC(lef,sct);
                
                var ict = OA(document.createElement("div"), {className: "item-container"});
                AC(lef,ict);

                renderSongList(song_list,ict);
                bindSongSearch(src,song_list, ict);
                aru.onclick = function(){ scrollSongList(ict, -1); };
                ard.onclick = function(){ scrollSongList(ict,  1); };

                src.addEventListener('focus', function () {
                    activateSongSearch(src);
                });
            }

            AC(rct, lef);
            
            var rgt = OA(document.createElement("div"), {className: "page-detail-header-container right-box"});
            AC(rct, rgt);
            
            var rii = OA(document.createElement("div"), {className: "thumbail right-inner"});
            var lei = OA(document.createElement("div"), {className: "detail-content left-inner"});
            AC(rgt, rii,lei);
            
            var dth = OA(document.createElement("div"), {className: "thumb-book"});
            var epc = OA(document.createElement("img"), {className: "lazy"});
            epc.setAttribute("data-src", HT + entityThumb(e));
            AC(dth, epc);
            AC(rii,dth);

            var dti = OA(document.createElement("div"), {className: "desc",innerHTML: e.name});
            AC(lei,dti);
            AC(lei,hmFavoriteButton('book',e));

            
        }else{
            var lef = OA(document.createElement("div"), {className: "left-box"});
            AC(rct, lef);
            var ict = OA(document.createElement("div"), {className: "item-container ls-container"});
            AC(lef,ict);
            
            renderPaginatedList('book', ict, renderBookList, getPagedEntityList('book'));
        }
        
        var tsm = OA(document.createElement("div"), {className: "toast-layer", id:"toastMenu"});
        AC(tsm,PMenu);
        AC(rct,tsm);
        
        arl.onclick = function () {smartBack('/');};
        fsc.onclick = function () {
            if (isFullscreen()) {
                exitFullscreen();
            } else {
                enterFullscreen();
            }
        };
        
        
                    
        ToastManager(); 

    }
    
    function CRMB(ars){
            
            var arl = OA(document.createElement("button"), {className: "arrow-btn", innerHTML: svg_arl});
            var mnu = OA(document.createElement("button"), {className: "arrow-btn", id: "MenuBtn", innerHTML: "☰"});
            mnu.setAttribute("data-target","toastMenu");
            var ply = OA(document.createElement("button"), {className: "arrow-btn", id: "playBtn", innerHTML: svg_play});
            var lop = OA(document.createElement("button"), {className: "arrow-btn loopBtn", id: "loopBtn", innerHTML: svg_repeat});
            var stf = OA(document.createElement("button"), {className: "arrow-btn", id: "StaffBtn",innerHTML: svg_score});
            var trb = OA(document.createElement("button"), {className: "arrow-btn", id: "TrackBarBtn",innerHTML: svg_control });
            var trs = OA(document.createElement("button"), {className: "arrow-btn", id: "TrackBarShow",innerHTML: svg_control });
            var bar = OA(document.createElement("button"), {className: "arrow-btn barToggleBtn", id: "barToggleBtn",innerHTML: "<span>📊</span>"});
            var sus = OA(document.createElement("button"), {className: "arrow-btn sustain-control", id: "sustainBtn",innerHTML: svg_sustian , title: "Sustain pedal", "aria-label": "Sustain pedal", "aria-pressed": "false"});
            var ins = OA(document.createElement("button"), {className: "aopen-btn arrow-btn", id: "InstrumentBtn",innerHTML: svg_harp});
            ins.onclick = function() {
                if (window.HMOpenSettingsSheet) window.HMOpenSettingsSheet(true);
            };
            var pno = OA(document.createElement("button"), {className: "arrow-btn", id: "PianoBtn",innerHTML: svg_piano});
            var stg = OA(document.createElement("button"), {className: "arrow-btn", id: "SettingBtn",innerHTML: svg_gear});
            stg.onclick = function() {
                if (window.HMOpenSettingsSheet) window.HMOpenSettingsSheet(false);
            };
            var fsc = OA(document.createElement("button"), {className: "arrow-btn", id: "fsBtn",innerHTML: svg_full, title: "Fullscreen", "aria-label": "Fullscreen"});

            AC(ars,arl,mnu,ply,lop,stf,trb,trs,bar,sus,ins,pno,stg,fsc);
            
            arl.onclick = function () {smartBack('/');};
            fsc.onclick = toggleScorikaFullscreen;
            syncFullscreenControls();
    }
    
    function renderSongRelations(song, container) {
        if (!song || !container) return;
        const books = Array.isArray(song.books) ? song.books : [];
        const authors = Array.isArray(song.authors) ? song.authors : [];
        if (!books.length && !authors.length) return;

        const root = OA(document.createElement("div"), {className:"song-relations"});

        function addGroup(label, items, baseUrl) {
            if (!items.length) return;
            const group = OA(document.createElement("div"), {className:"song-relation-group"});
            const title = OA(document.createElement("div"), {className:"song-relation-title", textContent:label});
            const links = OA(document.createElement("div"), {className:"song-relation-items"});
            items.forEach(function(item) {
                if (!item || item.id == null) return;
                const link = OA(document.createElement("a"), {
                    className:"song-relation-link",
                    href:baseUrl + item.id + "/" + (item.url || ""),
                    textContent:item.name || ""
                });
                links.appendChild(link);
            });
            if (links.childNodes.length) {
                AC(group, title, links);
                root.appendChild(group);
            }
        }

        addGroup("Books", books, HB);
        addGroup("Authors", authors, HA);
        if (root.childNodes.length) container.appendChild(root);
    }

    async function CRSP(ID) {
        
        if (ID) {
            document.body.classList.add("song-settings-ready");
            HMAPI.SN.currentSongId = ID;
            let e = SN.song && SN.song[ID];
            if (!e || e.full !== true) {
                try {
                    await gjs(['song', ID]);
                } catch (error) {
                    console.error("Unable to load complete song details:", error);
                }
                e = SN.song && SN.song[ID];
            }
            if (!e) {
                CRNF();
                return;
            }
            MCNT = OA(document.createElement("div"), {className: "content song-page"});
            AC(MCTR, MCNT);

            const ars = OA(document.createElement("div"), {className: "left-menu"});
            CRMB(ars);
            AC(MCNT, ars);

            const rct = OA(document.createElement("div"), {className: "rigth-content"});
            AC(MCNT, rct);

            const lef = OA(document.createElement("div"), {className: "left-box"});
            const ict = OA(document.createElement("div"), {className: "score-container"});
            const dtt = OA(document.createElement("div"), {className: "title"});
            const dt1 = OA(document.createElement("div"), {className: "text1", innerHTML: e.name});
            const dt2 = OA(document.createElement("div"), {className: "text2", innerHTML: entityName(e, 'fa')});
            AC(dtt, dt1, dt2);
            AC(ict, dtt);
            const favoriteButton = hmFavoriteButton('song',e);
            AC(ict, favoriteButton);
            renderSongRelations(e, ict);
            AC(lef, ict);

            // Reuse the existing controls. Move them only while the phone is in portrait,
            // then restore their original side-menu/title positions in landscape and desktop.
            const songTools = OA(document.createElement("div"), {className: "song-toolbar", "aria-label": "Song tools"});
            const trackBarShowButton = document.getElementById("TrackBarShow");
            const pianoButton = document.getElementById("PianoBtn");
            const trackBarNext = trackBarShowButton && trackBarShowButton.nextSibling;
            const pianoNext = pianoButton && pianoButton.nextSibling;
            const sustainButton = document.getElementById("sustainBtn");
            const loopButton = document.getElementById("loopBtn");
            const sustainNext = sustainButton && sustainButton.nextSibling;
            const loopNext = loopButton && loopButton.nextSibling;
            const favoriteNext = favoriteButton && favoriteButton.nextSibling;

            function syncSongToolbarPlacement() {
                const portraitMode = window.matchMedia("(orientation: portrait) and (max-width: 767px) and (pointer: coarse)").matches;
                if (portraitMode) {
                    [trackBarShowButton, pianoButton, sustainButton, loopButton, favoriteButton].forEach(function(button) {
                        if (button) songTools.appendChild(button);
                    });
                } else {
                    if (trackBarShowButton) {
                        if (trackBarNext && trackBarNext.parentNode === ars) ars.insertBefore(trackBarShowButton, trackBarNext);
                        else ars.appendChild(trackBarShowButton);
                    }
                    if (pianoButton) {
                        if (pianoNext && pianoNext.parentNode === ars) ars.insertBefore(pianoButton, pianoNext);
                        else ars.appendChild(pianoButton);
                    }
                    if (sustainButton) {
                        if (sustainNext && sustainNext.parentNode === ars) ars.insertBefore(sustainButton, sustainNext);
                        else ars.appendChild(sustainButton);
                    }
                    if (loopButton) {
                        if (loopNext && loopNext.parentNode === ars) ars.insertBefore(loopButton, loopNext);
                        else ars.appendChild(loopButton);
                    }
                    if (favoriteButton) {
                        if (favoriteNext && favoriteNext.parentNode === ict) ict.insertBefore(favoriteButton, favoriteNext);
                        else ict.appendChild(favoriteButton);
                    }
                }
            }

            AC(lef, songTools);
            syncSongToolbarPlacement();
            const songPortraitQuery = window.matchMedia("(orientation: portrait) and (max-width: 767px) and (pointer: coarse)");
            if (songPortraitQuery.addEventListener) songPortraitQuery.addEventListener("change", syncSongToolbarPlacement);
            else if (songPortraitQuery.addListener) songPortraitQuery.addListener(syncSongToolbarPlacement);

            const dst = OA(document.createElement("div"), {className: "score-layer"});
            const stf = OA(document.createElement("div"), {className: "staff collapsible", id: "staff-bar"});
            const stc = OA(document.createElement("div"), {className: "v-staff", id: "staff-" + e.id});
            AC(stf, stc);

            const trb = OA(document.createElement("div"), {className: "track-bar collapsible", id: "track-bar"});
            AC(dst, stf, trb);

            const dpl = OA(document.createElement("div"), {className: "progress-layer"});
            const mobilePlayButton = OA(document.createElement("button"), {
                className: "song-mobile-play",
                type: "button",
                innerHTML: "▶",
                title: "Play",
                "aria-label": "Play"
            });
            mobilePlayButton.addEventListener("click", function() {
                const mainPlayButton = document.getElementById("playBtn");
                if (mainPlayButton) {
                    mainPlayButton.click();
                    window.ScorikaSetPlaybackButtonIcon(mobilePlayButton, isPlaying);
                    const isPlaying = HMAPI.Transport && HMAPI.Transport.state === "play";
                    mobilePlayButton.setAttribute("aria-label", isPlaying ? "Pause" : "Play");
                    mobilePlayButton.title = isPlaying ? "Pause" : "Play";
                }
            });
            const prb = OA(document.createElement("div"), {className: "progress-info"});
            const bpm = OA(document.createElement("div"), {className: "tempo-display", innerHTML: '<label for="tempo">Tempo: </label><span id="tempoValue">60</span> BPM'});
            const psp = OA(document.createElement("span"), {innerHTML: "|"});
            const bar = OA(document.createElement("div"), {className: "barbeat-display", innerHTML: '<label for="barbeat">Bar : Beat → </label><span id="barBeatUI">1 : 1</span>'});
            const lop = OA(document.createElement("button"), {className: "loopBtn", id: "PrsloopBtn", innerHTML: svg_repeat});
            AC(prb, bpm, psp, bar, lop);

            const prc = OA(document.createElement("div"), {id: "progressContainer"});
            const prp = OA(document.createElement("div"), {id: "progressPlayed"});
            const prl = OA(document.createElement("div"), {id: "progressLoop"});
            const prm = OA(document.createElement("div"), {id: "barMarkers"});
            const prt = OA(document.createElement("div"), {id: "progressTimer", innerHTML: '<span id="cur">00:00</span> / <span id="tot">00:00</span>'});
            AC(prc, prp, prl, prm, prt);

            AC(dpl, mobilePlayButton, prc, prb);

            const nsh = OA(document.createElement("div"), {id: "show_note"});
            AC(lef, dst, dpl, nsh);
            AC(rct, lef);

            const rgt = OA(document.createElement("div"), {className: "page-detail-header-container right-box", id: "cpianoRightPanel"});
            const cpianoSlot = OA(document.createElement("div"), {className: "cpiano-right-slot", id: "cpianoRightSlot"});
            cpianoSlot.style.cssText = "width:100%;height:100%;min-width:0;display:flex;align-items:center;justify-content:center;overflow:hidden;";
            rgt.style.display = "none";
            rgt.style.zIndex = "1";
            AC(rgt, cpianoSlot);

            // Keep the guest instrument in the song flow on portrait phones:
            // toolbar -> guest instrument -> score. Restore the original right
            // panel placement everywhere else (desktop and landscape).
            function syncCPianoPlacement() {
                const portraitMode = window.matchMedia("(orientation: portrait) and (max-width: 767px) and (pointer: coarse)").matches;
                if (portraitMode) {
                    if (rgt.parentNode !== lef) lef.insertBefore(rgt, dst);
                } else if (rgt.parentNode !== rct) {
                    rct.appendChild(rgt);
                }
            }
            syncCPianoPlacement();
            if (songPortraitQuery.addEventListener) songPortraitQuery.addEventListener("change", syncCPianoPlacement);
            else if (songPortraitQuery.addListener) songPortraitQuery.addListener(syncCPianoPlacement);

            const cpianoToggle = document.getElementById("cpianoVisibilityToggle");
            function applyCPianoVisibility(visible) {
                if (visible) {
                    moveCPianoTo(cpianoSlot);
                    rgt.style.display = "flex";
                } else {
                    moveCPianoTo(cpianoParking);
                    rgt.style.display = "none";
                }
                if (cpianoToggle) {
                    cpianoToggle.checked = visible;
                    cpianoToggle.setAttribute("aria-checked", visible ? "true" : "false");
                }
            }

            if (cpianoToggle) {
                cpianoToggle.addEventListener("change", function() {
                    applyCPianoVisibility(cpianoToggle.checked);
                });
            }
            // CPiano is opt-in on every song page; it is not duplicated or reinitialized.
            applyCPianoVisibility(false);

            const xpn = OA(document.createElement("div"), {className: "b-piano x-piano-vis", id: "PianoLayer"});
            AC(xpn, PIANO);
            AC(lef, xpn);
            // In portrait, keep the piano roll immediately before the progress controls.
            if (dpl.parentNode === lef && xpn.parentNode === lef) {
                lef.insertBefore(xpn, dpl);
            }

            const tsm = OA(document.createElement("div"), {className: "toast-layer", id: "toastMenu"});
            AC(tsm, PMenu);
            AC(rct, tsm);

            applyScorikaSettingsPage("song");
            const settingsContent = document.querySelector("#topBarSettingsPanel .top-bar-settings-content");
            const settingsHeader = document.querySelector("#topBarSettingsPanel .top-bar-settings-header");
            const settingsFooter = document.getElementById("topBarSettingsFooter");
            const instrumentSettingsButton = document.getElementById("synthInstrumentSettingsBtn");
            const instrumentMenuButton = document.getElementById("InstrumentBtn");

            const synthCloseButton = TSetting.querySelector(".synth-settings-close");
            TSetting.classList.add("synth-settings-panel");
            InsList.classList.add("instrument-settings-panel");
            TSetting.style.display = "";
            InsList.style.display = "none";
            if (settingsContent && InsList.parentNode !== settingsContent) {
                AC(settingsContent, InsList);
            }
            function syncSettingsClosePlacement() {
                const portraitMode = window.matchMedia("(orientation: portrait) and (max-width: 767px) and (pointer: coarse)").matches;
                if (synthCloseButton) {
                    if (portraitMode && settingsFooter) {
                        settingsFooter.appendChild(synthCloseButton);
                        synthCloseButton.textContent = "Close";
                        synthCloseButton.style.display = "";
                    } else if (settingsHeader) {
                        settingsHeader.appendChild(synthCloseButton);
                        synthCloseButton.textContent = "✕";
                        synthCloseButton.style.display = "";
                    }
                }
            }
            syncSettingsClosePlacement();
            const settingsPortraitQuery = window.matchMedia("(orientation: portrait) and (max-width: 767px) and (pointer: coarse)");
            if (settingsPortraitQuery.addEventListener) settingsPortraitQuery.addEventListener("change", syncSettingsClosePlacement);
            else if (settingsPortraitQuery.addListener) settingsPortraitQuery.addListener(syncSettingsClosePlacement);

            window.HMShowInstrumentSettings = function(showInstruments) {
                TSetting.style.display = showInstruments ? "none" : "";
                InsList.style.display = showInstruments ? "" : "none";
                var headerBack = document.getElementById("topBarInstrumentBack");
                if (headerBack) headerBack.hidden = !(showInstruments && arguments.length > 1 && arguments[1] === true);
            };
            if (synthCloseButton) synthCloseButton.addEventListener("click", function() {
                if (window.HMCloseSettingsSheet) window.HMCloseSettingsSheet();
            });
            if (instrumentSettingsButton) instrumentSettingsButton.addEventListener("click", function() {
                if (window.HMSetInstrumentPanelReturn) window.HMSetInstrumentPanelReturn(true);
                window.HMShowInstrumentSettings(true, true);
            });
            if (instrumentMenuButton) instrumentMenuButton.onclick = function() {
                if (window.HMOpenInstrumentPanel) window.HMOpenInstrumentPanel({returnToSettings:false});
                else if (window.HMOpenSettingsSheet) window.HMOpenSettingsSheet(true);
            };

            // Set up editor controls immediately; the score data loads asynchronously.
            CHVW();
            ToastManager();
            initPianoNoteColors();
            try {
                const scorePage = document.getElementById("staff-" + e.id);
                await HMAPI.MusicXML(null, function() {
                    return !!scorePage && scorePage.isConnected;
                });
                const currentSongMeta = HMAPI.SN.song && HMAPI.SN.song[HMAPI.SN.currentSongId];
                const currentScoreId = currentSongMeta && currentSongMeta.id;
                const currentScoreModel = currentScoreId && HMAPI.tmp[currentScoreId]
                    ? HMAPI.tmp[currentScoreId].scoreModel
                    : null;
                initPianoOctaveRange(currentScoreModel);
            } catch (error) {
                // Keep the song page available if its score file cannot be loaded.
                console.error("Unable to initialize the MusicXML score:", error);
            }
        } else {
            document.body.classList.remove("song-settings-ready");
            if (TSetting) TSetting.style.display = "";
            if (InsList) InsList.style.display = "none";
            var MCNT = OA(document.createElement("div"), {className: "content"});
            AC(MCTR, MCNT);
            var lmn = OA(document.createElement("div"), {className: "left-menu"});
            var arl = OA(document.createElement("button"), {className: "arrow-btn", innerHTML: svg_arl});
            var mnu = OA(document.createElement("button"), {className: "arrow-btn", id: "MenuBtn", innerHTML: "☰"});
            mnu.setAttribute("data-target", "toastMenu");
            var aru = OA(document.createElement("button"), {className: "arrow-btn", innerHTML: svg_aru});
            var ard = OA(document.createElement("button"), {className: "arrow-btn", innerHTML: svg_ard});
            var fsc = OA(document.createElement("button"), {className: "arrow-btn", id: "fsBtn", innerHTML: svg_full, title: "Fullscreen", "aria-label": "Fullscreen"});

            AC(lmn, arl, mnu, aru, ard, fsc);
            fsc.onclick = toggleScorikaFullscreen;
            syncFullscreenControls();
            AC(MCNT, lmn);

            var rct = OA(document.createElement("div"), {className: "rigth-content"});
            AC(MCNT, rct);

            var lef = OA(document.createElement("div"), {className: "left-box"});
            AC(rct, lef);
            var ict = OA(document.createElement("div"), {className: "item-container ls-container"});
            AC(lef, ict);

            var allSongs = getPagedEntityList('song');
            if (allSongs.length) {
                var song_list = sortSongsByName(allSongs);
                var sct = OA(document.createElement("div"), {className: "sreach-container"});
                var src = OA(document.createElement("input"), {className: "search-input", type: "text", placeholder: "Search"});
                AC(sct, src);
                AC(lef, sct);

                var ict = OA(document.createElement("div"), {className: "item-container"});
                AC(lef, ict);
                renderPaginatedList('song', ict, renderSongList, song_list);
                bindSongSearch(src, song_list, ict);
                aru.onclick = function() { scrollSongList(ict, -1); };
                ard.onclick = function() { scrollSongList(ict, 1); };
                src.addEventListener('focus', function() { activateSongSearch(src); });
            } else {
                ict.innerHTML = "Song Library Is Empty";
            }

            var tsm = OA(document.createElement("div"), {className: "toast-layer", id: "toastMenu"});
            AC(tsm, PMenu);
            AC(rct, tsm);

            arl.onclick = function() { smartBack('/'); };
            fsc.onclick = function() {
                if (isFullscreen()) exitFullscreen();
                else enterFullscreen();
            };
            ToastManager();
        }
    }
    
    function renderAuthorList(items, dir) {
        dir.innerHTML = '';
        (items || []).forEach(function(e) {
            if (!e) return;
            var link = OA(document.createElement('a'), {className:'list-item book-item', href:HA + e.id + '/' + e.url});
            var inner = OA(document.createElement('div'), {className:'item-inner list-inner'});
            var art = OA(document.createElement('div'), {className:'artwork'});
            var thumb = OA(document.createElement('div'), {className:'thumb-book'});
            if (entityThumb(e)) {
                var image = OA(document.createElement('img'), {className:'lazy'});
                image.setAttribute('data-src', HT + entityThumb(e));
                AC(thumb, image);
            }
            AC(art, thumb);
            var texts = OA(document.createElement('div'), {className:'texts'});
            var name = OA(document.createElement('div'), {className:'title1', innerHTML:e.name || ''});
            var nameFa = OA(document.createElement('div'), {className:'title2', innerHTML:entityName(e, 'fa')});
            AC(texts, name, nameFa);
            AC(inner, art, texts);
            AC(link, inner);
            AC(dir, link);
        });
        ADE();
    }

    function CRAP(ID) {
        if (ID) {
            var e = SN.author && SN.author[ID];
            if (!e) return CRNF();

            var root = OA(document.createElement('div'), {className:'content'});
            var body = OA(document.createElement('div'), {className:'content m-top-6'});
            AC(MCTR, root);
            AC(root, body);
            if (entityThumb(e)) AC(body, OA(document.createElement('img'), {
                src:HT + entityThumb(e),
                className:'main-thumb'
            }));
            AC(body, OA(document.createElement('h1'), {innerHTML:e.name || ''}));
            AC(body, hmFavoriteButton('author',e));
            if (entityName(e, 'fa')) AC(body, OA(document.createElement('p'), {innerHTML:entityName(e, 'fa')}));

            var books = (e.books || []).map(function(id) { return SN.book[id]; }).filter(Boolean);
            if (books.length) {
                AC(body, OA(document.createElement('h2'), {innerHTML:'Books'}));
                var bookList = OA(document.createElement('div'), {className:'item-container'});
                AC(body, bookList);
                renderBookList(books, bookList);
            }

            var songs = (e.songs || []).map(function(id) { return SN.song[id]; }).filter(Boolean);
            if (songs.length) {
                AC(body, OA(document.createElement('h2'), {innerHTML:'Songs'}));
                var songList = OA(document.createElement('div'), {className:'item-container'});
                AC(body, songList);
                renderSongList(songs, songList);
            }
            return;
        }

        var root = OA(document.createElement('div'), {className:'content'});
        AC(MCTR, root);
        var list = OA(document.createElement('div'), {className:'item-container ls-container'});
        AC(root, list);
        renderPaginatedList('author', list, renderAuthorList, getPagedEntityList('author'));
    }

    /**
     * Unified search for Scorika's three content types.
     * Results previews are capped at five per type; category tabs show all
     * matches returned by the API, using each entity's established UI.
     */
    async function CRSR(query, selectedTab) {
        query = String(query || '').trim();
        selectedTab = selectedTab || 'result';
        const root = OA(document.createElement('div'), {className:'content scorika-search-page'});
        AC(MCTR, root);
        const header = OA(document.createElement('div'), {className:'search-header'});
        const input = OA(document.createElement('input'), {
            className:'search-input', type:'text', maxlength:100,
            placeholder:'Search songs, books, authors...', value:query,
            autocorrect:'off', autocapitalize:'off', spellcheck:'false'
        });
        const button = OA(document.createElement('button'), {className:'search-btn', type:'button', innerHTML:'Search'});
        header.append(input, button);
        root.append(header);
        const body = OA(document.createElement('div'), {className:'scorika-search-body'});
        root.append(body);

        function submitSearch() {
            const value = input.value.trim();
            if (value) chp('/search/' + encodeURIComponent(value));
        }
        button.addEventListener('click', submitSearch);
        input.addEventListener('keydown', function(event) {
            if (event.key === 'Enter' || event.keyCode === 13) submitSearch();
        });
        if (!query) { input.focus(); return; }

        body.innerHTML = '<p>Loading...</p>';
        try {
            const data = SN.search && SN.search.q === query ? SN.search : await gjs(['search', query, 1, LIST_PAGE_SIZE]);
            if (!root.isConnected) return;
            const categories = [
                {key:'songs', tab:'song', label:'Songs', items:data.songs || []},
                {key:'books', tab:'book', label:'Books', items:data.books || []},
                {key:'authors', tab:'author', label:'Authors', items:data.authors || []}
            ];
            const available = categories.filter(function(item) { return item.items.length > 0; });
            const allowedTabs = ['result'].concat(available.map(function(item) { return item.tab; }));
            if (allowedTabs.indexOf(selectedTab) < 0) selectedTab = 'result';
            body.innerHTML = '';
            const pageHeading = OA(document.createElement('div'), {className:'page-header m-top-1'});
            const pageTitle = OA(document.createElement('h1'), {
                className:'title',
                textContent:'Search results for "' + query + '"'
            });
            pageHeading.append(pageTitle);
            header.append(pageHeading);

            const tabs = OA(document.createElement('div'), {className:'scorika-search-tabs'});
            function addTab(key, label) {
                const link = OA(document.createElement('a'), {
                    className:'item' + (selectedTab === key ? ' active' : ''),
                    href:'/search/' + encodeURIComponent(query) + (key === 'result' ? '' : '/' + key),
                    innerHTML:label
                });
                link.addEventListener('click', function(event) {
                    event.preventDefault();
                    chp(link.href);
                });
                tabs.append(link);
            }
            addTab('result', 'Result');
            available.forEach(function(item) { addTab(item.tab, item.label); });
            header.append(tabs);

            if (!available.length) {
                body.append(OA(document.createElement('div'), {className:'search-no-results', innerHTML:'No results found'}));
                return;
            }

            function makeSection(label, tab) {
                const section = OA(document.createElement('section'), {className:'search-result-section'});
                const row = OA(document.createElement('div'), {className:'section-header'});
                const title = OA(document.createElement('h2'), {className:'title', innerHTML:label});
                if (selectedTab === 'result') {
                    const more = OA(document.createElement('a'), {
                        href:'/search/' + encodeURIComponent(query) + '/' + tab,
                        innerHTML:'See all'
                    });
                    more.addEventListener('click', function(event) {
                        event.preventDefault();
                        chp(more.href);
                    });
                    row.append(title, more);
                } else {
                    row.append(title);
                }
                section.append(row);
                return section;
            }
            function renderBookCards(items, section) {
                const strip = OA(document.createElement('div'), {className:'search-book-strip'});
                items.forEach(function(item) {
                    const link = OA(document.createElement('a'), {className:'search-book-card', href:HB + item.id + '/' + item.url});
                    const thumb = OA(document.createElement('div'), {className:'search-book-thumb'});
                    const path = entityThumb(item);
                    if (path) {
                        const image = OA(document.createElement('img'), {className:'lazy'});
                        image.setAttribute('data-src', HT + path);
                        image.alt = item.name || '';
                        thumb.append(image);
                    }
                    const title = OA(document.createElement('div'), {className:'search-book-title', textContent:item.name || ''});
                    link.append(thumb, title);
                    strip.append(link);
                });
                section.append(strip);
            }
            function renderAuthorCards(items, section, isGrid) {
                const strip = OA(document.createElement('div'), {className:'search-author-strip' + (isGrid ? ' search-author-grid' : '')});
                items.forEach(function(item) {
                    const link = OA(document.createElement('a'), {className:'search-author-card', href:HA + item.id + '/' + item.url});
                    const thumb = OA(document.createElement('div'), {className:'search-author-thumb'});
                    const path = entityThumb(item);
                    if (path) {
                        const image = OA(document.createElement('img'), {className:'lazy'});
                        image.setAttribute('data-src', HT + path);
                        image.alt = item.name || '';
                        thumb.append(image);
                    } else {
                        thumb.textContent = (item.name || '?').charAt(0);
                    }
                    const name = OA(document.createElement('div'), {className:'search-author-name', textContent:item.name || ''});
                    link.append(thumb, name);
                    strip.append(link);
                });
                section.append(strip);
            }

            function appendSearchPage(category, section, items) {
                const chunk = OA(document.createElement('div'), {className:'search-page-chunk'});
                if (category === 'songs') {
                    renderSongList(items, chunk);
                } else if (category === 'books') {
                    renderBookList(items, chunk);
                } else {
                    renderAuthorCards(items, chunk, true);
                }
                section.append(chunk);
                lazyLoad();
            }

            function addSearchPaging(section, category, item) {
                const pageInfo = SN.search && SN.search.pagination && SN.search.pagination[category];
                if (!pageInfo || pageInfo.has_more !== true) return;
                const button = OA(document.createElement('button'), {
                    className:'paging-button', type:'button', innerHTML:'Load more'
                });
                button.addEventListener('click', function() {
                    if (section._searchPagingRequest) return;
                    const nextPage = (Number((SN.search.pagination[category] || {}).page) || 1) + 1;
                    button.disabled = true;
                    button.innerHTML = 'Loading...';
                    section._searchPagingRequest = gjs(['search', query, nextPage, LIST_PAGE_SIZE, category]).then(function(updated) {
                        if (!root.isConnected) return;
                        const latest = updated.pagination && updated.pagination[category];
                        const newItems = updated[category] || [];
                        appendSearchPage(category, section, newItems.slice(item.items.length));
                        item.items = newItems;
                        if (button.parentNode) button.parentNode.removeChild(button);
                        if (latest && latest.has_more === true) addSearchPaging(section, category, item);
                    }).catch(function(error) {
                        console.error('Unable to load the next search page:', error);
                        button.disabled = false;
                        button.innerHTML = 'Retry';
                    }).then(function() {
                        section._searchPagingRequest = null;
                    });
                });
                section.append(button);
            }

            if (selectedTab === 'result') {
                available.forEach(function(item) {
                    const section = makeSection(item.label, item.tab);
                    if (item.key === 'songs') {
                        const list = OA(document.createElement('div'), {className:'search-song-preview'});
                        renderSongList(item.items.slice(0, 5), list);
                        section.append(list);
                    } else if (item.key === 'books') {
                        renderBookCards(item.items.slice(0, 5), section);
                    } else {
                        renderAuthorCards(item.items.slice(0, 5), section, false);
                    }
                    body.append(section);
                });
            } else {
                const item = available.filter(function(category) { return category.tab === selectedTab; })[0];
                if (item) {
                    const section = makeSection(item.label, item.tab);
                    appendSearchPage(item.key, section, item.items);
                    body.append(section);
                    addSearchPaging(section, item.key, item);
                }
            }
            if (selectedTab !== 'result') {
                root.addEventListener('scroll', function() {
                    if (!isScrollPagingEnabled()) return;
                    if (root.scrollTop + root.clientHeight < root.scrollHeight - 80) return;
                    const activeSection = body.querySelector('.search-result-section');
                    const nextButton = activeSection && activeSection.querySelector('.paging-button');
                    if (nextButton && !nextButton.disabled) nextButton.click();
                });
            }
            ADE();
            lazyLoad();
        } catch (error) {
            if (!root.isConnected) return;
            body.innerHTML = '<p class="search-no-results">Search failed. Please try again.</p>';
            console.error('Scorika search failed:', error);
        }
    }

    function CRAC() {
        MCTR.innerHTML='';
        const root=OA(document.createElement('div'),{className:'content account-settings-page'});
        const shell=OA(document.createElement('div'),{className:'hm-account-shell'});
        const account=OA(document.createElement('div'),{});
        AC(shell,account);AC(root,shell);AC(MCTR,root);RenderAccountTab(account);
        const settings=OA(document.createElement('section'),{className:'hm-account-card'});
        const row=OA(document.createElement('div'),{className:'setting-item focusable',role:'switch',tabIndex:0});
        const label=OA(document.createElement('span'),{innerHTML:'Load next page on scroll'});
        const toggle=OA(document.createElement('span'),{className:'setting-toggle'});
        const knob=OA(document.createElement('span'));
        const desc=OA(document.createElement('p'),{className:'account-setting-description',innerHTML:'When enabled, the next 20 items load automatically near the end of Books, Songs, or Authors lists. Otherwise, use Load more.'});
        AC(toggle,knob);AC(row,label,toggle);settings.append(OA(document.createElement('h2'),{innerHTML:'Settings'}),row,desc);
        function apply(v){toggle.classList.toggle('on',v);row.setAttribute('aria-checked',v?'true':'false');}
        function save(v){var x=hmReadSettings();x.scrollPaging=v;hmWriteJSON('hm_settings',x);apply(v);}
        function change(){save(row.getAttribute('aria-checked')!=='true');}
        apply(hmReadSettings().scrollPaging===true);row.addEventListener('click',change);
        row.addEventListener('keydown',function(ev){if(ev.key==='Enter'||ev.key===' '){ev.preventDefault();change();}});
        shell.append(settings);
        const synth=OA(document.createElement('section'),{className:'hm-account-card'});
        synth.append(OA(document.createElement('h2'),{innerHTML:'Synthesizer'}),OA(document.createElement('div'),{className:'hm-synth-placeholder',innerHTML:'Synthesizer settings will be available here.'}));
        shell.append(synth);
    }
    function CRNF(){
        // not found page

        MCNT = OA(document.createElement("div"), {className: "content"});
        AC(MCTR,MCNT);
        
        var dtx = OA(document.createElement("div"), {className: "error-message-container"});
        var tx1 = OA(document.createElement("div"), {className: "text1 m-top-1-5", innerHTML: "Page not found!"});
        var tx2 = OA(document.createElement("div"), {className: "text2", innerHTML: "The requested page was not found"});
        var btn = OA(document.createElement("a"), {className: "btn btn-sm btn-model-4 m-top-1-5", type:"button", innerHTML: "Back to home",href: HP});
        AC(dtx,tx1,tx2,btn);

        var tsm = OA(document.createElement("div"), {className: "toast-layer", id:"toastMenu"});
        AC(tsm,PMenu);
        AC(MCNT,tsm);
        
        
        
        AC(MCNT,dtx);
        btn.addEventListener("click", ()=>{
            chp(HP);
        });
            
        ToastManager();
    }
    
    function CRCS(ar,au,ul,ly){

        var sec = OA(document.createElement("div"), {className: "section-carousel-container m-top-6"});
        var cnt = OA(document.createElement("div"), {className: "container"});
        
        var i;
        for (i = 0; i < ar.length; i++) {
            var e = ar[i];
            e.book_url = e.book_url || au;
            var el = OA(document.createElement("div"), {className: "book-box"});
            var ela = OA(document.createElement("a"), {href: ul+e.id+'/'+e.url});
            var elb = OA(document.createElement("div"), {className: "box ratio ratio-3x4"});
            var sep = OA(document.createElement("span"), {className: "placeholder"});
            var epc = OA(document.createElement("img"), {className: "lazy"});
            epc.setAttribute("data-src", HT + entityThumb(e));
            AC(elb,sep,epc);
            AC(ela,elb);
            var et1 = OA(document.createElement("div"), {className: "text1"});
            et1.innerHTML = e.name;
            
            AC(el,ela,et1);
            AC(cnt,el);
            
        }
  
        AC(sec,cnt);
        AC(ly,sec);

    }

    function CRLS(ar,au,ul){

        var sec = OA(document.createElement("div"), {className: "section-carousel-container m-top-6"});
        var cnt = OA(document.createElement("div"), {className: "container"});
        
        var i;
        for (i = 0; i < ar.length; i++) {
            var e = ar[i];
            e.book_url = e.book_url || au;
            var el = OA(document.createElement("div"), {className: "book-box"});
            var ela = OA(document.createElement("a"), {href: ul+e.id+'/'+e.url});
            var elb = OA(document.createElement("div"), {className: "box ratio ratio-3x4"});
            var sep = OA(document.createElement("span"), {className: "placeholder"});
            var epc = OA(document.createElement("img"), {className: "lazy"});
            epc.setAttribute("data-src", HT + entityThumb(e));
            AC(elb,sep,epc);
            AC(ela,elb);
            var et1 = OA(document.createElement("div"), {className: "text1"});
            et1.innerHTML = e.name;
            
            AC(el,ela,et1);
            AC(cnt,el);
            
        }
  
        AC(sec,cnt);
        AC(MCNT,sec);

    }



    
    function buildAllTops() {
        ['book', 'song', 'author'].forEach(function(type) {
            var items = getEntityList(type);
            SN['top_' + type] = items.filter(function(item) {
                return item && item.meta && Number(item.meta.act) === 2;
            }).map(function(item) {
                return item.id;
            });
            SN['promoted_' + type] = items.filter(function(item) {
                return item && item.meta && Number(item.meta.act) === 3;
            }).map(function(item) {
                return item.id;
            });
        });
    }
    
    HMAPI.SAP = function (arr, index, done) {
        index = index || 0;

        var promise = (async function() {
            if (!arr || !arr.length) return;

            for (var i = index; i < arr.length; i++) {
                try {
                    await gjs(arr[i]);
                } catch (err) {
                    // Preserve the previous behavior: continue loading after an item error.
                }
            }
        })();

        if (typeof done === 'function') {
            return promise.then(
                function() { done(); },
                function(err) { done(err); }
            );
        }

        return promise;
    };

    HMAPI.SAPREADY = function(deviceInfo){
        HM_APP_READY = true;
        HM_RemoveSplash();
        buildAllTops();
        CRAB();
        CRNB();
        bindSearchTrigger();
        CheckLoginStatus(function(){ if ((window.location.pathname || '').split('/')[1] === 'account') chp(); });
        chp();
        console.log("🌐 READ - with device info:", deviceInfo);
    }
    
    /** Shared active-route handling for CRNB and CRAB */
    function updateNavigationActive(root, selector, activeClass) {
        if (!root) return;

        var path = window.location.pathname || '/';
        while (path.length > 1 && path.charAt(path.length - 1) === '/') {
            path = path.slice(0, -1);
        }

        var items = root.querySelectorAll(selector);
        var i, itemPath;

        for (i = 0; i < items.length; i++) {
            itemPath = items[i].getAttribute('data-route') || '';
            items[i].classList.remove(activeClass);
            items[i].removeAttribute('aria-current');

            if (!itemPath) continue;
            while (itemPath.length > 1 && itemPath.charAt(itemPath.length - 1) === '/') {
                itemPath = itemPath.slice(0, -1);
            }

            if (itemPath === path ||
                (itemPath !== '/' && path.indexOf(itemPath + '/') === 0)) {
                items[i].classList.add(activeClass);
                items[i].setAttribute('aria-current', 'page');
            }
        }
    }

    function updateCRNBActive() {
        updateNavigationActive(
            document.querySelector('.navbar-m .menu'),
            '.item',
            'active'
        );
    }

    function updateCRABActive() {
        updateNavigationActive(
            document.querySelector('.app-bar-nav'),
            '.app-bar-item[data-route]',
            'app-bar-item-active'
        );
    }

    function CRNB() {
        var root = document.querySelector('.navbar-m');
        if (!root || root._scorikaBuilt) return;

        root._scorikaBuilt = true;
        root.innerHTML = '';

        var nav = OA(document.createElement('nav'), { className: 'menu' });
        nav.setAttribute('aria-label', 'Mobile navigation');

        var items = [
            { href: '/', label: 'Home', icon: svg_home },
            { href: '', label: 'Search', search: true, icon: svg_search_menu },
            { href: '/instrument', label: 'Instrument', icon: svg_keyboard },
            { href: '/book', label: 'Books', icon: svg_books },
            { href: '/song', label: 'Songs', icon: svg_songs },
            { href: '/account', label: 'Account', icon: svg_account }
        ];

        items.forEach(function (it) {
            var a = OA(document.createElement('a'), {
                className: it.search ? 'item search' : 'item',
                href: it.search ? '#' : it.href
            });

            a.setAttribute('data-route', it.href || '');
            a.setAttribute('aria-label', it.label);
            a.append(
                OA(document.createElement('span'), { innerHTML: it.icon }),
                OA(document.createElement('span'), { className: 'label', innerHTML: it.label })
            );

            if (it.search) a.setAttribute('role', 'button');
            nav.append(a);
        });

        root.append(nav);
        updateCRNBActive();
    }

    function CRAB() {
        var root = document.querySelector('.app-bar');
        if (!root || root._scorikaBuilt) return;

        root._scorikaBuilt = true;
        root.innerHTML = '';

        var nav = OA(document.createElement('div'), { className: 'app-bar-nav' });
        var items = [
            { href: '/', label: 'Home', icon: svg_home },
            { label: 'Search', icon: svg_search_menu, search: true },
            { href: '/instrument', label: 'Instrument', icon: svg_keyboard },
            { href: '/book', label: 'Books', icon: svg_books },
            { href: '/song', label: 'Songs', icon: svg_songs },
            { href: '/account', label: 'Account', icon: svg_account, id: 'nav-account' },
            { label: 'Full View', icon: svg_full, id: 'FSBtn', fullView: true },
            { label: 'Menu', icon: svg_menu, id: 'nav-menu', target: 'toastMenu' },
            { label: 'Settings', icon: svg_settings, id: 'appbar-settings', settingsSheet: true },
            { label: 'Fullscreen', icon: svg_full, id: 'appbar-player-fullscreen', playerFullscreen: true }
        ];

        var i, item, image, label;
        for (i = 0; i < items.length; i++) {
            item = OA(document.createElement(items[i].href ? 'a' : 'div'), {
                className: 'app-bar-item' + (items[i].search ? ' search' : '')
            });

            if (items[i].href) {
                item.href = items[i].href;
                item.setAttribute('data-route', items[i].href);
            }
            if (items[i].id) item.id = items[i].id;
            if (items[i].target) item.setAttribute('data-target', items[i].target);

            item.setAttribute('aria-label', items[i].label);

            image = OA(document.createElement('div'), {
                className: 'app-bar-item-image',
                innerHTML: items[i].icon
            });
            label = OA(document.createElement('p'), { innerHTML: items[i].label });
            AC(item, image, label);

            if (items[i].search || items[i].fullView || items[i].target || items[i].playerFullscreen || items[i].settingsSheet) {
                item.setAttribute('role', 'button');
                item.setAttribute('tabindex', '0');
            }
            if (items[i].fullView || items[i].playerFullscreen) {
                item.onclick = toggleScorikaFullscreen;
            } else if (items[i].settingsSheet) {
                item.onclick = function() {
                    if (window.HMOpenSettingsSheet) window.HMOpenSettingsSheet(false);
                };
            }

            AC(nav, item);
        }

        root.append(nav);
        updateCRABActive();
        syncFullscreenControls();
    }

    function bindSearchTrigger() {
        var buttons = document.querySelectorAll('.app-bar-item.search, .navbar-m .item.search');
        var i;

        for (i = 0; i < buttons.length; i++) {
            if (buttons[i]._scorikaSearchBound) continue;
            buttons[i]._scorikaSearchBound = true;

            buttons[i].addEventListener('click', function (e) {
                if (e && e.preventDefault) e.preventDefault();
                CRPS.open();
            });
        }
    }


    function ADE(){
            var AA = [];
            
            var MENA = document.querySelectorAll(".app-bar-nav a, .navbar-m .menu a:not(.search)");
            var BBox = document.querySelectorAll(".book-box a");
            var CItm = document.querySelectorAll(".content a");
            AA.push.apply(AA, MENA);
            AA.push.apply(AA, BBox);
            AA.push.apply(AA, CItm);

        //console.log(AA);
            
            for (var i = 0; i < AA.length; i++) {
                var e = AA[i];
                if (e.getAttribute('listener') !== 'true') {
                    e.setAttribute('listener','true');

                    (function(el){
                        el.addEventListener('click', function(h){
                            h = h || window.event;
                            if (h.preventDefault) h.preventDefault();
                            h.returnValue = false;
                            chp(el.href);
                            return false;
                        }, false);
                    })(e);
                }
            }
            
            AA = [];
    }

})(window); 

/*
function openSearchOverlay() {
    var overlay = document.getElementById('tv-search-overlay');
    if(!overlay) return;
    overlay.className = overlay.className.replace('tv-hidden', '');
    document.getElementById('tv-search-input').focus();
}

document.getElementById('tv-close-btn').onclick = function () {
    document.getElementById('tv-search-overlay').className = 'tv-hidden';
};

document.getElementById('tv-search-btn').onclick = function () {
    performTvSearch(document.getElementById('tv-search-input').value);
};

function performTvSearch(query) {
    var results = document.getElementById('tv-search-results');
    results.innerHTML = '';

    if (!query) return;

    var data = [
        'Music Player',
        'Settings',
        'Video Library',
        'Account',
        'About App'
    ];

    for (var i = 0; i < data.length; i++) {
        if (data[i].toLowerCase().indexOf(query.toLowerCase()) !== -1) {
            var div = document.createElement('div');
            div.tabIndex = 0;
            div.innerHTML = data[i];
            results.appendChild(div);
        }
    }

    if (results.innerHTML === '') {
        results.innerHTML = '<div>No results</div>';
    }
}
        
*/
        function cancelFullScreen() {
            var el = document;
            var fn = el.exitFullscreen || el.webkitExitFullscreen || el.mozCancelFullScreen || el.cancelFullScreen;
            if (fn) { // cancel full screen.
                fn.call(el);
            } else if (typeof window.ActiveXObject !== "undefined") { // Older IE.
                var wscript = new ActiveXObject("WScript.Shell");
                if (wscript) wscript.SendKeys("{F11}");
            }
        }

        function requestFullScreen(el) {
            if (!el) return false;
            var fn = el.requestFullscreen || el.webkitRequestFullScreen || el.mozRequestFullScreen || el.msRequestFullscreen;
            if (fn) {
                fn.call(el);
            } else if (typeof window.ActiveXObject !== "undefined") { // Older IE.
                var wscript = new ActiveXObject("WScript.Shell");
                if (wscript) wscript.SendKeys("{F11}");
            }
            return false
        }

        function toggleFullScreen(el) {
            var target = null;
            var icon   = null;
            var fsEl   = document.body || document.getElementsByTagName('body')[0];

            if (!el || typeof el === 'number') {
                target = window.event && window.event.srcElement ? window.event.srcElement : null;
                if (!target || target.nodeType !== 1) return false;
                icon = target.getElementsByTagName('div')[0];
                if (!icon) return false;
                
                el = document.body || document.getElementsByTagName("body")[0];
            }else {
                fsEl = el ;
            }    
    
            var svg_fulsc = '<svg  fill="currentColor" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg"><path d="M4 1.5C2.61929 1.5 1.5 2.61929 1.5 4V8.5C1.5 9.05228 1.94772 9.5 2.5 9.5H3.5C4.05228 9.5 4.5 9.05228 4.5 8.5V4.5H8.5C9.05228 4.5 9.5 4.05228 9.5 3.5V2.5C9.5 1.94772 9.05228 1.5 8.5 1.5H4Z" /><path d="M20 1.5C21.3807 1.5 22.5 2.61929 22.5 4V8.5C22.5 9.05228 22.0523 9.5 21.5 9.5H20.5C19.9477 9.5 19.5 9.05228 19.5 8.5V4.5H15.5C14.9477 4.5 14.5 4.05228 14.5 3.5V2.5C14.5 1.94772 14.9477 1.5 15.5 1.5H20Z" /><path d="M20 22.5C21.3807 22.5 22.5 21.3807 22.5 20V15.5C22.5 14.9477 22.0523 14.5 21.5 14.5H20.5C19.9477 14.5 19.5 14.9477 19.5 15.5V19.5H15.5C14.9477 19.5 14.5 19.9477 14.5 20.5V21.5C14.5 22.0523 14.9477 22.5 15.5 22.5H20Z" /><path d="M1.5 20C1.5 21.3807 2.61929 22.5 4 22.5H8.5C9.05228 22.5 9.5 22.0523 9.5 21.5V20.5C9.5 19.9477 9.05228 19.5 8.5 19.5H4.5V15.5C4.5 14.9477 4.05228 14.5 3.5 14.5H2.5C1.94772 14.5 1.5 14.9477 1.5 15.5V20Z" /></svg>';
            var svg_fulex = '<svg fill="currentColor" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg"><path d="M7 9.5C8.38071 9.5 9.5 8.38071 9.5 7V2.5C9.5 1.94772 9.05228 1.5 8.5 1.5H7.5C6.94772 1.5 6.5 1.94772 6.5 2.5V6.5H2.5C1.94772 6.5 1.5 6.94772 1.5 7.5V8.5C1.5 9.05228 1.94772 9.5 2.5 9.5H7Z" /><path d="M17 9.5C15.6193 9.5 14.5 8.38071 14.5 7V2.5C14.5 1.94772 14.9477 1.5 15.5 1.5H16.5C17.0523 1.5 17.5 1.94772 17.5 2.5V6.5H21.5C22.0523 6.5 22.5 6.94772 22.5 7.5V8.5C22.5 9.05228 22.0523 9.5 21.5 9.5H17Z" /><path d="M17 14.5C15.6193 14.5 14.5 15.6193 14.5 17V21.5C14.5 22.0523 14.9477 22.5 15.5 22.5H16.5C17.0523 22.5 17.5 22.0523 17.5 21.5V17.5H21.5C22.0523 17.5 22.5 17.0523 22.5 16.5V15.5C22.5 14.9477 22.0523 14.5 21.5 14.5H17Z" /><path d="M9.5 17C9.5 15.6193 8.38071 14.5 7 14.5H2.5C1.94772 14.5 1.5 14.9477 1.5 15.5V16.5C1.5 17.0523 1.94772 17.5 2.5 17.5H6.5V21.5C6.5 22.0523 6.94772 22.5 7.5 22.5H8.5C9.05228 22.5 9.5 22.0523 9.5 21.5V17Z" /></svg>';

            var isFull = document.fullscreenElement || document.webkitIsFullScreen || document.mozFullScreen;
            if (isFull) {
                icon.innerHTML = svg_fulsc;
                cancelFullScreen();
                fsEl.className = fsEl.className.replace(/\bfullscreen\b/, '');
            } else {
                icon.innerHTML = svg_fulex;
                requestFullScreen(fsEl);
                fsEl.className += ' fullscreen';
            }
            return false;
        }

</script>
<script>
<!-- ====== HELPER ====== -->
// Resolve the 1-based MusicXML MIDI program through the database catalog.
function getInstrumentByProgram(midiProgram) {
    var programNumber = parseInt(midiProgram, 10);
    if (!isFinite(programNumber) || programNumber < 1 || programNumber > 128) return null;
    var catalog = window.HMAPI && window.HMAPI.SN;
    if (!catalog || !catalog.instrumentReady) return null;
    return catalog.instrumentByProgram[String(programNumber)] || null;
}
<!-- ====== بارگذاری HMAPI ====== -->

(function(HMAPI){

    var HMAPI = HMAPI || {};
    // Reuse the catalog instance initialized by the main application scope.
    var SN = HMAPI.SN;
    var tmp = HMAPI.tmp = {};
    
    // =============================
    // AudioContext Helper
    // =============================
    var ctx = null;
    var Samplerate = 44100;
    function getCtx(){
        if(!ctx) ctx = new (window.AudioContext || window.webkitAudioContext)({latencyHint: "interactive", sampleRate:Samplerate});
        return ctx;
    }
    
    HMAPI.getAudioCtx = getCtx;
    
    HMAPI.resumeAudio = function(){
        var c = getCtx();
        if(c.state === "suspended") c.resume();
    };

    // Voice state is separate from the physical key state. A pitch may have
    // multiple simultaneous voices (including repeated notes while Sustain is on).
    HMAPI._activeNotes = {}; // compatibility index: voiceId -> voice
    HMAPI._heldNoteQueues = {};
    HMAPI._playbackVoiceByEventId = {};
    HMAPI._voiceIdCounter = 1;
    HMAPI.sustain = false; // global pedal default
    HMAPI.sustainChannels = {};

    function getVoiceChannel(trackId, track) {
        var channel = track && (
            track.midiChannel != null ? track.midiChannel :
            track.channel != null ? track.channel :
            track.midi && track.midi.channel != null ? track.midi.channel :
            null
        );
        return channel == null ? "track:" + trackId : "midi:" + channel;
    }

    function isSustainEnabled(channelKey) {
        return Object.prototype.hasOwnProperty.call(HMAPI.sustainChannels, channelKey)
            ? HMAPI.sustainChannels[channelKey] === true
            : HMAPI.sustain === true;
    }

    function stopVoice(voice) {
        if (!voice || voice.stopped) return;
        voice.stopped = true;
        try {
            if (voice.source && typeof voice.source.stop === "function") voice.source.stop();
        } catch (error) {}
        delete HMAPI._activeNotes[voice.id];
        if (voice.playbackEventId != null && HMAPI._playbackVoiceByEventId) {
            delete HMAPI._playbackVoiceByEventId[voice.playbackEventId];
        }
        removeVoiceFromQueue(voice);
    }

    // Musical note release: fade this voice briefly instead of cutting its
    // SoundFont sample abruptly. Hard stops (seek/stop/cleanup) still use stopVoice.
    function releaseVoice(voice, releaseSeconds) {
        if (!voice || voice.stopped) return;
        var ctx = getCtx();
        var endTime = ctx.currentTime + (releaseSeconds == null ? 0.035 : releaseSeconds);
        voice.stopped = true;
        try {
            if (voice.voiceGain && voice.voiceGain.gain) {
                var gain = voice.voiceGain.gain;
                var current = typeof gain.value === "number" ? gain.value : 1;
                if (typeof gain.cancelScheduledValues === "function") gain.cancelScheduledValues(ctx.currentTime);
                if (typeof gain.setValueAtTime === "function") gain.setValueAtTime(current, ctx.currentTime);
                if (typeof gain.linearRampToValueAtTime === "function") {
                    gain.linearRampToValueAtTime(0.0001, endTime);
                } else {
                    gain.value = 0;
                }
            }
            if (voice.source && typeof voice.source.stop === "function") {
                voice.source.stop(endTime + 0.005);
            }
        } catch (error) {
            try { if (voice.source && typeof voice.source.stop === "function") voice.source.stop(); } catch (stopError) {}
        }
        delete HMAPI._activeNotes[voice.id];
        if (voice.playbackEventId != null && HMAPI._playbackVoiceByEventId) {
            delete HMAPI._playbackVoiceByEventId[voice.playbackEventId];
        }
        removeVoiceFromQueue(voice);
    }

    function removeVoiceFromQueue(voice) {
        var queue = HMAPI._heldNoteQueues[voice.queueKey];
        if (!queue) return;
        var index = queue.indexOf(voice.id);
        if (index >= 0) queue.splice(index, 1);
        if (!queue.length) delete HMAPI._heldNoteQueues[voice.queueKey];
    }

    HMAPI.setSustain = function(enabled, channelKey) {
        var value = enabled === true;
        if (channelKey != null) {
            HMAPI.sustainChannels[String(channelKey)] = value;
        } else {
            HMAPI.sustain = value;
            HMAPI.sustainChannels = {};
        }

        // Releasing the pedal stops only voices whose physical note-off has
        // already happened. Notes still held by the player keep sounding.
        Object.keys(HMAPI._activeNotes).forEach(function(id) {
            var voice = HMAPI._activeNotes[id];
            if (!voice || !voice.released) return;
            if (channelKey != null && voice.channelKey !== String(channelKey)) return;
            if (!isSustainEnabled(voice.channelKey)) {
                releaseVoice(voice, 0.045);
            }
        });
        HMAPI.emit("sustainChange", value, channelKey == null ? null : String(channelKey));
        return value;
    };
    
    var masterGain = null;

    function getMasterGain(){
        if(!masterGain){
            masterGain = getCtx().createGain();
            masterGain.gain.value = 1;
            masterGain.connect(getCtx().destination);
        }
        return masterGain;
    }
    
    HMAPI.getMasterGain = getMasterGain;

    // =============================
    // Event system
    // =============================
    HMAPI._events = {};
    HMAPI.on = function(ev, fn){
        if(!HMAPI._events[ev]) HMAPI._events[ev] = [];
        HMAPI._events[ev].push(fn);
    };
    HMAPI.emit = function(ev){
        if(!HMAPI._events[ev]) return;
        var args = Array.prototype.slice.call(arguments, 1);
        HMAPI._events[ev].forEach(function(fn){
            fn.apply(null, args);
        });
    };
    
    // =============================
    // SoundFont Loader
    // =============================
    HMAPI.Soundfont = {};
    HMAPI.defaultInstrument = 'acoustic_grand_piano';
    HMAPI.midiProgram = '1';
    HMAPI.defaultFormat = 'ogg';
    HMAPI.defaultUrl = '/soundfont/';

    var buffersByInstrument = {};
    var buffersByInstrumentMidi = {};
    var loading = {};

    function noteNameToMidi(noteName) {
        const match = String(noteName || "").trim().match(/^([A-Ga-g])([#b♯♭]{0,2})(-?\d+)$/);
        if (!match) return null;

        const semitones = { C: 0, D: 2, E: 4, F: 5, G: 7, A: 9, B: 11 };
        const accidental = match[2].replace(/♯/g, "#").replace(/♭/g, "b");
        const offset = [...accidental].reduce((sum, symbol) =>
            sum + (symbol === "#" ? 1 : -1), 0);
        return (Number(match[3]) + 1) * 12 +
            semitones[match[1].toUpperCase()] + offset;
    }

    function buildInstrumentMidiIndex(instrumentName) {
        const index = new Map();
        for (const [sampleName, buffer] of Object.entries(buffersByInstrument[instrumentName] || {})) {
            const midi = noteNameToMidi(sampleName);
            if (midi !== null && !index.has(midi)) index.set(midi, buffer);
        }
        buffersByInstrumentMidi[instrumentName] = index;
    }

    HMAPI.loadInstrument = function(opts, cb, onError){
        opts = opts || {};
        var name = opts.Instrument || HMAPI.defaultInstrument;
        var fmt = opts.audioFormat || HMAPI.defaultFormat;
        var url = opts.soundfontUrl || HMAPI.defaultUrl;

        if (buffersByInstrument[name]) {
            if (typeof cb === "function") cb();
            return;
        }

        if (loading[name]) {
            loading[name].push({ onLoad: cb, onError: onError });
            return;
        }

        loading[name] = [{ onLoad: cb, onError: onError }];

        function finish(error) {
            var waiters = loading[name] || [];
            delete loading[name];

            if (error) {
                delete buffersByInstrument[name];
                waiters.forEach(function(waiter) {
                    if (typeof waiter.onError === "function") waiter.onError(error);
                    else console.error("Unable to load SoundFont instrument:", name, error);
                });
                return;
            }

            waiters.forEach(function(waiter) {
                if (typeof waiter.onLoad === "function") waiter.onLoad();
            });
        }

        var script = document.createElement("script");
        script.src = url + name + "-" + fmt + ".js";
        script.onload = function() {
            buildBuffers(name, finish);
        };
        script.onerror = function() {
            finish(new Error("SoundFont file failed to load: " + script.src));
            if (script.parentNode) script.parentNode.removeChild(script);
        };
        document.head.appendChild(script);
    };

    function buildBuffers(name, cb){
        buffersByInstrument[name] = {};
        var sf = HMAPI.Soundfont[name];

        if (!sf) {
            cb(new Error("SoundFont data was not found for instrument: " + name));
            return;
        }

        var notes = Object.keys(sf);
        if (!notes.length) {
            cb(new Error("SoundFont contains no notes for instrument: " + name));
            return;
        }

        var done = 0;
        var decoded = 0;

        function completeOne() {
            done++;
            if (done === notes.length) {
                if (decoded > 0) {
                    buildInstrumentMidiIndex(name);
                    cb();
                } else {
                    cb(new Error("No SoundFont notes could be decoded for instrument: " + name));
                }
            }
        }

        notes.forEach(function(n){
            try {
                var b64 = sf[n].replace(/^data:audio\/ogg;base64,/, "");
                var ab = Base64Binary.decodeArrayBuffer(b64);
                getCtx().decodeAudioData(ab, function(buffer){
                    buffersByInstrument[name][n] = buffer;
                    decoded++;
                    completeOne();
                }, function(){
                    completeOne();
                });
            } catch (error) {
                completeOne();
            }
        });
    }

    function base64ToArrayBuffer(b64){
        var binary = atob(b64), len = binary.length;
        var buf = new ArrayBuffer(len), view = new Uint8Array(buf);
        for(var i=0;i<len;i++) view[i]=binary.charCodeAt(i);
        return buf;
    }
    
    // =============================
    // Change Track Instrument
    // =============================

    HMAPI.onInstrumentSelect = function(inst){

        var trackId = HMAPI.activeTrackId || 1;
        var t = HMAPI.Tracks[trackId];
        if(!t) return;
    
        t.instrument = inst;
        t.sound = inst;

    };
    
    HMAPI.activeTrackId = null;

    HMAPI.setActiveTrack = function(trackId){
        if(!HMAPI.Tracks || !HMAPI.Tracks[trackId]) return;
    
        HMAPI.activeTrackId = trackId;
        updateActiveTrackUI(trackId);

    };

    // =============================
    // Multi-track
    // =============================
    HMAPI.Tracks = {};
    HMAPI.TrackIdCounter = 1;
    HMAPI.masterVolume = 85;

    HMAPI.createTrack = function(opts){
        opts = opts || {};
        var id = HMAPI.TrackIdCounter++;
        var ctx = HMAPI.getAudioCtx();

        var masterVolume = opts.volume || HMAPI.masterVolume;
        var Gain = (masterVolume / 127) * 4 - 1;

        var gainNode = ctx.createGain();
        //gainNode.gain.value = 3;
        gainNode.connect(HMAPI.getMasterGain());
            console.log(opts);
        var track = {
            id: id,

            // Musical
            instrument: opts.instrument || HMAPI.defaultInstrument,
            program: opts.program || HMAPI.defaultProgram || 0,
            sound: opts.sound || opts.instrument || HMAPI.defaultInstrument,
            midiChannel: opts.midiChannel != null ? opts.midiChannel :
                (opts.channel != null ? opts.channel : null),
            transpose: opts.transpose || 0,
    
            // Data
            notes: opts.notes || [],
            events: opts.events || [],
            duration: opts.duration || 0,
            tempo: opts.tempo || 120,
    
            // Audio
            gainNode: gainNode,
    
            // State (برای دیباگ)
            _createdAt: Date.now()
        };

        HMAPI.Tracks[id] = track;

        return track;
    };


    // Disconnect audio nodes belonging to tracks that are being replaced.
    HMAPI.disposeTracks = function(){
        // Stop the old timeline before removing the tracks it references.
        if(HMAPI.Transport) {
            HMAPI.Transport.stop();
            if(HMAPI.Transport.loop) {
                HMAPI.Transport.loop.enabled = false;
                HMAPI.Transport.loop.startBar = 0;
                HMAPI.Transport.loop.endBar = 0;
            }
        }

        // Empty the scheduler so it cannot dispatch events from the previous song.
        if(HMAPI.Scheduler && typeof HMAPI.Scheduler.loadTracks === "function") {
            HMAPI.Scheduler.loadTracks([]);
        }

        HMAPI.stopAllNotes();

        Object.keys(HMAPI.Tracks || {}).forEach(function(id){
            var track = HMAPI.Tracks[id];
            if(track && track.gainNode){
                try {
                    track.gainNode.disconnect();
                } catch(error) {}
                track.gainNode = null;
            }
        });

        HMAPI.Tracks = {};
        HMAPI.TrackIdCounter = 1;
        HMAPI.activeTrackId = null;

        if(typeof HMAPI.resetTrackUIState === "function") {
            HMAPI.resetTrackUIState();
        }
    };

    // =============================
    // Play Note
    // =============================
    HMAPI.noteOn = function(note,trackId,playbackEventId){
        var isManualPianoInput = trackId == null;
        var requestedTrackId = isManualPianoInput ? (HMAPI.activeTrackId || 1) : trackId;
        var track = HMAPI.Tracks && HMAPI.Tracks[requestedTrackId];
        if (!track || !track.gainNode || typeof track.gainNode.connect !== "function") {
            console.warn("Piano input ignored: selected track has no audio output.", {
                trackId: requestedTrackId,
                activeTrackId: HMAPI.activeTrackId
            });
            return;
        }

        var sound = track.sound || HMAPI.defaultInstrument;
        var instrumentBuffers = buffersByInstrument[sound];
        if (!instrumentBuffers) return;

        // SoundFont samples are named with flats (Db4), while MusicXML may
        // spell the same pitch with sharps (C#4). Resolve by MIDI pitch.
        var buffer = instrumentBuffers[note] ||
            buffersByInstrumentMidi[sound]?.get(noteNameToMidi(note));
        if (!buffer) {
            console.warn("SoundFont sample not found:", { sound: sound, note: note, trackId: requestedTrackId });
            return;
        }

        var source = getCtx().createBufferSource();
        source.buffer = buffer;
        var voiceGain = getCtx().createGain();
        voiceGain.gain.value = 1;
        source.connect(voiceGain);
        voiceGain.connect(track.gainNode);
        source.start();

        var voiceId = String(HMAPI._voiceIdCounter++);
        var queueKey = (isManualPianoInput ? "manual" : "track:" + requestedTrackId) + ":" + note;
        var voice = {
            id: voiceId,
            source: source,
            voiceGain: voiceGain,
            playbackEventId: playbackEventId == null ? null : String(playbackEventId),
            note: note,
            trackId: requestedTrackId,
            channelKey: getVoiceChannel(requestedTrackId, track),
            manual: isManualPianoInput,
            queueKey: queueKey,
            released: false,
            stopped: false
        };
        HMAPI._activeNotes[voiceId] = voice;
        if (voice.playbackEventId != null) {
            HMAPI._playbackVoiceByEventId[voice.playbackEventId] = voiceId;
        }
        if (!HMAPI._heldNoteQueues[queueKey]) HMAPI._heldNoteQueues[queueKey] = [];
        HMAPI._heldNoteQueues[queueKey].push(voiceId);

        console.log("🎹 NOTE ON", "track:", requestedTrackId, "sound:", sound, "note:", note);
        // Keep manual key presses out of the score-playback highlight channel.
        HMAPI.emit("noteOn", note, isManualPianoInput ? null : requestedTrackId);
        if (isManualPianoInput) HMAPI.emit("manualNoteOn", note);
        return voiceId;
    };

    HMAPI.noteOff = function(note,trackId,playbackEventId){
        var isManualPianoInput = trackId == null;
        var requestedTrackId = isManualPianoInput ? (HMAPI.activeTrackId || 1) : trackId;
        // Manual visual release follows the physical pointer/key release,
        // even if the corresponding audio voice was already cleaned up.
        // This prevents a highlighted key from getting stuck on glide input.
        if (isManualPianoInput) HMAPI.emit("manualNoteOff", note);

        var queueKey = (isManualPianoInput ? "manual" : "track:" + requestedTrackId) + ":" + note;
        var queue = HMAPI._heldNoteQueues[queueKey];
        var voice = null;

        // Scheduled score events carry an identity so overlapping unison notes
        // release their own source, never another voice from the FIFO queue.
        if (playbackEventId != null) {
            var exactVoiceId = HMAPI._playbackVoiceByEventId[String(playbackEventId)];
            var exactVoice = exactVoiceId && HMAPI._activeNotes[exactVoiceId];
            if (exactVoice && !exactVoice.released && !exactVoice.stopped) {
                voice = exactVoice;
                removeVoiceFromQueue(voice);
            }
            delete HMAPI._playbackVoiceByEventId[String(playbackEventId)];
        } else if (queue && queue.length) {
            // Manual key presses and legacy events retain FIFO pairing.
            while (queue.length && !voice) {
                var voiceId = queue.shift();
                var candidate = HMAPI._activeNotes[voiceId];
                if (candidate && !candidate.released && !candidate.stopped) voice = candidate;
            }
            if (!queue.length) delete HMAPI._heldNoteQueues[queueKey];
        }
        if (!voice) return;

        voice.released = true;

        // Visual state follows the physical key release, not the audio tail.
        HMAPI.emit("noteOff", note, isManualPianoInput ? null : requestedTrackId);

        if (!isSustainEnabled(voice.channelKey)) {
            releaseVoice(voice, 0.035);
        }
    };

    // Playback scheduler events fan out here to the audio engine. The piano
    // visualizer listens to these exact same events independently.
    HMAPI.on("playbackNoteOn", function(event) {
        if (!event || event.source !== "scheduler") return;
        HMAPI.noteOn(event.note, event.trackId, event.eventId);
    });
    HMAPI.on("playbackNoteOff", function(event) {
        if (!event || event.source !== "scheduler") return;
        HMAPI.noteOff(event.note, event.trackId, event.eventId);
    });

    // Hard cleanup for stop, seek, loop boundaries and song replacement.
    HMAPI.stopAllNotes = function(){
        Object.keys(HMAPI._activeNotes || {}).forEach(function(id) {
            var voice = HMAPI._activeNotes[id];
            if (!voice) return;
            if (!voice.released) {
                HMAPI.emit("noteOff", voice.note, voice.manual ? null : voice.trackId);
                if (voice.manual) HMAPI.emit("manualNoteOff", voice.note);
            }
            stopVoice(voice);
        });
        HMAPI._heldNoteQueues = {};
        HMAPI._playbackVoiceByEventId = {};
    };

    // Lost focus must never leave manually-triggered voices or highlights stuck.
    // This is an emergency hard release, not a pedal-sustained note-off.
    HMAPI.stopManualNotes = function(){
        Object.keys(HMAPI._activeNotes || {}).forEach(function(id) {
            var voice = HMAPI._activeNotes[id];
            if (!voice || !voice.manual) return;
            if (!voice.released) {
                HMAPI.emit("noteOff", voice.note, null);
                HMAPI.emit("manualNoteOff", voice.note);
            }
            removeVoiceFromQueue(voice);
            stopVoice(voice);
        });
    };

    // A lost window focus must not leave a manually pressed key sounding.
    window.addEventListener("blur", HMAPI.stopManualNotes);
    
    HMAPI.setTrackMute = function(mute,trackId){
        var t = HMAPI.Tracks[trackId];
        if(!t || !t.gainNode) return;
    
        var g = t.gainNode.gain;
        var now = getCtx().currentTime;
        g.cancelScheduledValues(now);
        g.setTargetAtTime(mute ? 0 : 1, now, 0.01);
    
        console.log("🎚 Track", trackId, mute ? "MUTED" : "UNMUTED");
    };
    
    HMAPI.setGlobalMute = function(mute){
        var g = getMasterGain().gain;
        var now = getCtx().currentTime;
        g.cancelScheduledValues(now);
        g.setTargetAtTime(mute ? 0 : 1, now, 0.02);
    };

})(HMAPI);


// =============================
// Transport (Standalone, ES5)
// =============================
(function(root){

    // -------------------------
    // ایجاد آبجکت Transport
    // -------------------------
    var T = root.Transport = {

        // -------------------------
        // State
        // -------------------------
        tempo: 120,          // سرعت آهنگ (BPM)
        state: "stop",       // stop | play | pause

        startTime: 0,        // زمان شروع AudioContext
        pauseBeat: 0,        // موقعیت فعلی (به بیت)

        songDuration: 0,     // طول کل آهنگ به بیت
        beatsPerBar: 4,      // تعداد بیت در هر Bar
        beatType: 4,         // نوع نت (برای آینده)

        // -------------------------
        // Loop
        // -------------------------
        loop: {
            enabled: false,
            startBar: 0,
            endBar: 0
        },

        // -------------------------
        // Internal
        // -------------------------
        _lastBeat: 0,
        _tickInterval: null,
        _tickRate: 20, // ms

        // -------------------------
        // Time & Position
        // -------------------------
        getBeat: function(){

            // وقتی پلی نیست
            if(this.state !== "play") return this.pauseBeat;
        
            // beat واقعی بر اساس AudioContext
            var rawBeat = (HMAPI.getAudioCtx().currentTime - this.startTime) * (this.tempo / 60);
    
            return rawBeat;
        },

        getBar: function(){
            return Math.floor(this.getBeat() / this.beatsPerBar);
        },

        // -------------------------
        // Controls
        // -------------------------
        setTempo: function(t){
            var tempo = Number(t);
            if (!isFinite(tempo) || tempo <= 0) return false;
            this.tempo = tempo;
            return true;
        },

        play: function(){
            if(this.state === "play") return;

            HMAPI.resumeAudio();

            this.startTime = HMAPI.getAudioCtx().currentTime - (this.pauseBeat * 60 / this.tempo);

            this.state = "play";
            this._startTick();
            
            console.log("🚦 Transport.play", {
              pauseBeat: this.pauseBeat,
              startTime: this.startTime
            });
            HMAPI.log('🚦 Song Play');
        },

        pause: function(){
            if(this.state !== "play") return;
            this.pauseBeat = this.getBeat();
            this.state = "pause";
            
            console.log("🚦 Transport.pause", {
              pauseBeat: this.pauseBeat,
              startTime: this.startTime
            });
            HMAPI.log('🚦 Song Pause');
        },

        stop: function(){
            this.state = "stop";
            this.pauseBeat = 0;
            this._lastBeat = 0;

            // A stopped transport must not leave scheduled or sustained notes sounding.
            if(typeof HMAPI.stopAllNotes === "function") {
                HMAPI.stopAllNotes();
            }
            HMAPI.emit && HMAPI.emit("stop");
        },

        // -------------------------
        // Seek
        // -------------------------
        seekBeat: function(beat){

            if(beat < 0) beat = 0;
            if(this.songDuration && beat > this.songDuration){
                beat = this.songDuration;
            }
            

            
            // Stop notes from the previous playback position before rescheduling.
            if (typeof HMAPI.stopAllNotes === "function") HMAPI.stopAllNotes();

            this.pauseBeat = beat;
        
            // اگر در حال پخش است → مرجع زمان Audio را هم اصلاح کن
            if(this.state === "play"){
                this.startTime = HMAPI.getAudioCtx().currentTime - (beat * 60 / this.tempo);
            }
        
            // ریست داخلی (Scheduler-safe)
            this.resetAfterSeek(beat);
            
           /* if(HMAPI.Scheduler){
                HMAPI.Scheduler.lastBeat = beat;
            
                for(var i=0;i<HMAPI.Scheduler.events.length;i++){
                    if(HMAPI.Scheduler.events[i].startTime >= beat){
                        HMAPI.Scheduler.events[i].played = false;
                    }
                }
            }
        */    
            if(HMAPI.Scheduler){
                HMAPI.Scheduler.lastBeat = beat;
            
                HMAPI.Scheduler.events.forEach(function(ev){
                    if(ev.startTime >= beat){
                        ev.played = false;  // نت‌های بعد از بیت آماده اجرا
                    } else {
                        ev.played = true;   // نت‌های قبل از بیت skip شوند
                    }
                });
            }
            
            console.log("✅ seekBeat", {
              seekBeat: beat,
              startTime: this.startTime
            });
        
            // اطلاع به UI
            HMAPI.emit && HMAPI.emit("seek", beat);
        },
        
        seekBar: function(barIndex){
            if(!this.barMap || !this.barMap.length) return;
        
            // محافظت در برابر barIndex نامعتبر
            if(barIndex < 0) barIndex = 0;
            if(barIndex >= this.barMap.length + 1) barIndex = this.barMap.length;
            barIndex = barIndex-1;
        
            // پیدا کردن startBeat واقعی از barMap
            var barInfo = this.barMap[barIndex];
            var beat = (barInfo && typeof barInfo.startBeat === "number") ? barInfo.startBeat : 0;
        
            // Stop notes from the previous bar before rescheduling.
            if (typeof HMAPI.stopAllNotes === "function") HMAPI.stopAllNotes();

            this.pauseBeat = beat;
        
            // اگر در حال پخش است → مرجع زمان Audio را هم اصلاح کن
            if(this.state === "play"){
                this.startTime = HMAPI.getAudioCtx().currentTime - (beat * 60 / this.tempo);
            }
        
            // ریست داخلی (Scheduler-safe)
            this.resetAfterSeek(beat);
            
            // ریست Scheduler مشابه seekBeat
            if(HMAPI.Scheduler){
                HMAPI.Scheduler.lastBeat = beat;
            
                HMAPI.Scheduler.events.forEach(function(ev){
                    if(ev.startTime >= beat){
                        ev.played = false;
                    } else {
                        ev.played = true;
                    }
                });
            }
        
            console.log("✅ seekBar executed → bar", barIndex + 1, "beat", beat);
        
            // اطلاع‌رسانی به UI
            HMAPI.emit && HMAPI.emit("seek", {bar: barIndex, beat: beat});
        },
        
        // -------------------------
        // Loop API
        // -------------------------
        
        // ============================
        // Loop API (BarMap-aware)
        // ============================
        setLoopBars: function(startBar, endBar){
        
            var map = this.barMap;
            if(!map || !map.length) return;
        
            // محافظ
            if(startBar < 0) startBar = 0;
            if(endBar > map.length) endBar = map.length;
        
            var startInfo = map[startBar];
            var endInfo   = map[endBar];
        
            if(!startInfo) return;
        
            this.loop.enabled   = true;
            this.loop.startBar  = startBar;
            this.loop.endBar    = endBar;
        
            this.loop.startBeat = startInfo.startBeat;
            this.loop.endBeat   = endInfo
                ? endInfo.startBeat
                : this.songDuration;
        },

        clearLoop: function(){
            this.loop.enabled   = false;
            this.loop.startBar  = 0;
            this.loop.endBar    = 0;

            if(HMAPI.Scheduler){
                HMAPI.Scheduler.reset();
                HMAPI.Scheduler.events.forEach(function(ev){
                    ev.played = false; // همه نت‌ها دوباره قابل پخش
                });
            }
        },

        isLooping: function(){
            return this.loop.enabled;
        },
        
        // ============================
        // Reset Timeline After Seek
        // ============================
        resetAfterSeek: function(beat){
        
            // مرجع زمان
            this.currentBeat = beat;
        
            // جلوگیری از پرش Scheduler
            this._lastBeat   = beat;
            this._lastTime   = performance.now();
        
            // پاک کردن صف نُت‌های آینده
            if(this._scheduler){
                this._scheduler.clear && this._scheduler.clear();
            }
        },

        // -------------------------
        // Tick
        // -------------------------
        _startTick: function(){
            if(this._tickInterval) return;

            var self = this;
            this._tickInterval = setInterval(function(){
                self._tick();
            }, this._tickRate);
        },
        
        _tick: function(){
            if(this.state !== "play") return;
        
            var beat = this.getBeat();
            var bar  = this.getBar();
        

        // -------- LOOP --------
        // -------- (BarMap-based) --------
        if(this.loop.enabled && beat >= this.loop.endBeat){

            var targetBeat = this.loop.startBeat;
        
            // Release notes that would otherwise sustain across the loop boundary.
            if (typeof HMAPI.stopAllNotes === "function") HMAPI.stopAllNotes();

            // --- 1. reset زمان AudioContext ---
            this.startTime =
                HMAPI.getAudioCtx().currentTime - (targetBeat * 60 / this.tempo);
        
            // --- 2. reset وضعیت داخلی Transport ---
            this.pauseBeat = targetBeat;
            this._lastBeat = targetBeat;
        
            // --- 3. reset Scheduler (مثل seek دستی) ---
            if(HMAPI.Scheduler){
                HMAPI.Scheduler.reset();
        
                HMAPI.Scheduler.events.forEach(function(ev){
                    // نت‌هایی که قبل از لوپ بودن → اجرا نشدن
                    if(ev.startTime < targetBeat){
                        ev.played = true;
                    }else{
                        ev.played = false;
                    }
                });
            }
        
            HMAPI.emit && HMAPI.emit("loop", {
                fromBar: this.loop.endBar,
                toBar:   this.loop.startBar
            });
        
            return;
        }
                
    /*        // --- LOOP JUMP ---
            var targetBeat = this.loop.startBeat;
            
            // 1. ریست مرجع زمان Audio
            this.startTime = HMAPI.getAudioCtx().currentTime - (targetBeat * 60 / this.tempo);
            
            // 2. ریست وضعیت داخلی
            this.pauseBeat = targetBeat;
            this._lastBeat = targetBeat;
            
            // 3. ریست Scheduler (حیاتی)
            if(HMAPI.Scheduler){
                // ریست Scheduler
                HMAPI.Scheduler.reset();
            
                HMAPI.Scheduler.events.forEach(function(ev){
            
                    // اگر نت قبل از ابتدای لوپه → نخور
                    if(ev.startTime < T.loop.startBeat){
                        ev.played = true;
                        return;
                    }
            
                    // اگر داخل بازه لوپه → اجازه اجرا در هر دور
                    if(ev.startTime >= T.loop.startBeat &&
                       ev.startTime <  T.loop.endBeat){
                        ev.played = false;
                        return;
                    }
            
                    // اگر بعد از لوپه → فعلاً بلاک
                    ev.played = true;
                });
            }

            HMAPI.emit && HMAPI.emit("loop", {
                fromBar: this.loop.endBar,
                toBar:   this.loop.startBar
            });
    
            return;
        }
    */    
            // -------- END SONG --------
            if(this.songDuration && beat >= this.songDuration){
                this.stop();
                HMAPI.emit && HMAPI.emit("ended");
                return;
            }
        
            this._lastBeat = beat;
        }


    };

})(HMAPI);

// =============================
// TrackBar Click / Seek 
// =============================
(function(HMAPI){

    // =============================
    // playFromBar
    // =============================
    HMAPI.playFromBar = function(barIndex){

        var T = HMAPI.Transport;
        var song = HMAPI.currentSong;

        if(!T || !song ){
            console.warn("⚠ Transport or Song not ready");
            return;
        }

        var barInfo = song.flatBarMap[barIndex];
        if(typeof T.seekBeat === "function"){
            T.seekBeat(barInfo.startBeat);
        } 
    };

})(HMAPI);

// ============================
// Load MusicXML from URL
// ============================
var VF = (typeof VexFlow !== 'undefined')? VexFlow:'';
(function(HMAPI){
    
    var tmp = HMAPI.tmp;

    HMAPI.loadMusicXML = function(Sid, url, callback, isCurrent) {
        const promise = new Promise(function(resolve, reject) {
            const request = new XMLHttpRequest();
            request.open("GET", url, true);

            request.onload = function() {
                if (request.status !== 200) {
                    reject(new Error("MusicXML load failed: " + url));
                    return;
                }

                const xml = request.responseXML;
                if (!xml) {
                    reject(new Error("MusicXML parse failed: " + url));
                    return;
                }

                try {
                    // Do not let an obsolete request render into a newer page.
                    if (typeof isCurrent === "function" && !isCurrent()) {
                        resolve(null);
                        return;
                    }

                    tmp[Sid].xml = xml;
                    const song = HMAPI.parseMusicXML(Sid);
                    if (!song) {
                        throw new Error("MusicXML produced no song data");
                    }

                    // Check again before VexFlow mutates the score DOM.
                    if (typeof isCurrent === "function" && !isCurrent()) {
                        resolve(null);
                        return;
                    }

                    HMAPI.VexFlow(Sid);
                    resolve(song);
                } catch (error) {
                    reject(error);
                }
            };

            request.onerror = function() {
                reject(new Error("MusicXML network request failed: " + url));
            };

            request.onabort = function() {
                reject(new Error("MusicXML request was aborted: " + url));
            };

            request.send();
        });

        // Keep compatibility with any older callback-based caller.
        if (typeof callback === "function") {
            promise.then(
                function(song) { callback(song); },
                function(error) {
                    console.error(error);
                    callback(null);
                }
            );
            return;
        }

        return promise;
    };;

})(HMAPI);
</script>
<script src="/js/musicxml-parser.js"></script>
<script>
// =============================
// MusicXML Loader Fixed (Multi-Track, Independent Staffs, ES5)
// + Measure Model
// + Repeat Support
// =============================

(function(HMAPI){

    HMAPI.parseMusicXML = function(Sid, callback){
        var tmp = HMAPI.tmp;
        if (!tmp || !tmp[Sid] || !tmp[Sid].xml) {
            throw new Error("MusicXML document is not loaded for score: " + Sid);
        }
        if (!HMAPI.MusicXmlParser || typeof HMAPI.MusicXmlParser.parse !== "function") {
            throw new Error("Scorika MusicXML Parser module is not loaded.");
        }

        var scoreModel = HMAPI.MusicXmlParser.parse(tmp[Sid].xml);
        var legacyOutput = HMAPI.MusicXmlParser.toLegacy(scoreModel);
        tmp[Sid].scoreModel = scoreModel;
        tmp[Sid].MXLJSON = legacyOutput.MXLJSON;

        if (typeof callback === "function") callback(legacyOutput.song);
        return legacyOutput.song;
    };

})(HMAPI);


if (typeof HMAPI.MusicXml === 'undefined') HMAPI.MusicXml = {};

(function(HMAPI){
    
        var tmp = HMAPI.tmp;
        var MusicXml = HMAPI.MusicXml;
        var MXTTMP = {};
        const XWidth = 1.1;
        var vf,RS;
        
        
        var song = {
            tempo: 120,
            duration: 0,
            barMap: [],
            parts: [],
            tracks: [],
            beatsPerBar: 4,
            beatType: 4,
            instruments: []
        };
        
        
    //    var registry = new VF.Registry();
	//    VF.Registry.enableDefaultRegistry(registry);

        	function Vid(id) {console.log('dddddddddddd',RS);
                var el = RS.getElementById(id);
                if (!el) {
                    console.warn('registry id not found:', id);
                    return null;
                }
                return el;
            }
            
        // ============================
        
        function ExpXml(xmlDoc) {
            if(xmlDoc.documentElement.nodeName == 'score-partwise'){
                const Score = xmlDoc.getElementsByTagName('score-partwise')[0];
                XmlVer = Score.getAttribute("version");
                Part = Score.querySelectorAll("part");
            }
        }

        function TimeSignature(b,sb) {
             return b+'/'+sb;
        } 
        
        
        // ============================
        // Export Part
        // ============================

        var MXLJSON = HMAPI.MXLJSON = {};
 
        HMAPI.StaffPrint = function(Sid,vF,rs,Sc){
            
            vf = vF;
            RS = rs; 
            var MXL   = tmp[Sid].MXLJSON;
            var parts = MXL.part;
            var xW =1;
            var xMargin = 30; // فاصله از سمت چپ
            var xS = xMargin;
            var SBF = 9;
            var Sc = Sc || 1;
            var lastClef = [];
            var playbackMeasureLayouts = window.__scorikaPlaybackMeasureLayouts || [];
            window.__scorikaPlaybackMeasureLayouts = playbackMeasureLayouts;
            var playbackSourceBeat = 0;
            var canonicalMeasures = (
                tmp[Sid].scoreModel &&
                tmp[Sid].scoreModel.parts &&
                tmp[Sid].scoreModel.parts.length
            ) ? tmp[Sid].scoreModel.parts[0].measures : []; 

            // 1️⃣ پیدا کردن تعداد حداکثر Measures بین پارت‌ها
            var maxMeasures = 0;
            for (var p = 0; p < parts.length; p++) {
                if (!parts[p].staff) continue;
                for (var s = 0; s < parts[p].staff.length; s++) {
                    var mlen = parts[p].staff[s].measure.length;
                    if (mlen > maxMeasures) maxMeasures = mlen;
                }
            }
            console.log('maxMeasures',parts);

            // 2️⃣ حلقه روی Measures → ساخت System
            for (var Mi = 0; Mi < maxMeasures; Mi++) {
                
                var width = 100;
                var vWidth = null;
                var staveModels = [];
                var voicesForWidth = [];
        
                for (var Pi = 0; Pi < parts.length; Pi++) {
                    var P = parts[Pi];
                    if (!P.staff) continue;
                    if (!lastClef[Pi]) lastClef[Pi] = [];
                    var PN = '';
                    if(P.name){PN=P.name;}
        
                    for (var Si = 0; Si < P.staff.length; Si++) {
                        var S = P.staff[Si];
                        var M = S.measure[Mi];
                        if (!M || !M.voice) continue;
                        
                        // lastClef update
                        if (M.clef && M.clef.clef) {
                            lastClef[Pi][Si] = M.clef.clef;
                        }
                        
                        var vfVoices = [];
                        
                        
                        for (var vi = 0; vi < M.voice.length; vi++) {
                            
                            var V = M.voice[vi];
                            var voiceNotes = V.note;
                    
                            var Nid = {p: P.id,s: S.id ,m:Mi+1, v:V.id};
                            
                            var PVS = ExtNote(voiceNotes, lastClef[Pi][Si],Nid);
                            vfVoices.push(PVS.v);
                            voicesForWidth.push(PVS.w);
                        }

                        staveModels.push({
                            part: Pi,
                            partName: PN,
                            staff: Si,
                            measure: M,
                            voices: vfVoices
                        });
                    }
                }
        
                if (!staveModels.length) continue;

                // 3️⃣ محاسبه عرض داینامیک سیستم
                
                var minW = Math.max(Math.max.apply(null, voicesForWidth));
                // Time signatures are stave modifiers. Reserve the widest one once
                // for the shared system width (staves are vertically aligned).
                var timeSigWidth = 0;
                for (var ti = 0; ti < staveModels.length; ti++) {
                    var time = staveModels[ti].measure.time;
                    if (time && time.time) {
                        timeSigWidth = Math.max(
                            timeSigWidth,
                            new VF.TimeSignature(time.time).getWidth()
                        );
                    }
                }
                var sysWidth = width + (minW*xW) + timeSigWidth;
                var system = null ;
                
                function CrtSys() {
                    

                    system = vf.System({
                        x: xS,
                        y:6,
                   //     autoWidth: true,
                        width: sysWidth,
                        spaceBetweenStaves: SBF
                    });
                    return system;
                }
                
                
                // 4️⃣ ساخت Staves و اضافه کردن Attributes
                
                
                var Scnt=null;
                for (var i = 0; i < staveModels.length; i++) {

                    var SM = staveModels[i];
                    var M  = SM.measure;
                    if(i===0){CrtSys();} 

                    var stave = system.addStave({

                         voices: SM.voices
                    });
       
                    // Attributes
                    if (M.clef) stave.setClef(M.clef.clef);
                //    if (M.clef) score.set({ clef: M.clef.clef });
                    if (M.key)  stave.setKeySignature(M.key.key);
                    if (M.time){
                        stave.addTimeSignature(M.time.time);   // passing the custom padding in pixels ('4/4', 25)
                    }
                    var modifiers = stave.getModifiers();

                    if (Mi > 0) stave.setMeasure(Mi + 1);
                //    const text = new VF.StaveText('Foo bar', VF.Modifier.Position.ABOVE, { shift_x: 0, shift_y: 0 });
                //    if (Mi === 0) stave.addModifier(text)
                //    stave.setText("Violin", VF.Modifier.Position.LEFT);
                    
                    //
                //    stave.setWidth(300);   
                //    system.factory.stave.setWidth(100);
                //    if (M.clef) system.factory.stave.setClef(M.clef.clef);

                    var BarLeft = null;
                    var BarRight = null;
                    if (M.barline){
                            for (var b = 0; b < M.barline.length; b++) {
                                var bl = M.barline[b];
                                if (bl.location === 'left'){ 
                                    BarLeft = bl.bartype;
                                    stave.setBegBarType(bl.bartype);
                                }
                                if (bl.location === 'right'){
                                    BarRight = bl.bartype;
                                    stave.setEndBarType(bl.bartype);
                                }
                            }
                        }else if (Mi === 0){
                            stave.setBegBarType(1);
                        }
                        
                    var staffCount = parts[SM.part].staff.length;
                    
                   
                    
                    if (staffCount === 2){ if(!Scnt){Scnt = i+1;}}
                    
                    if (staffCount === 2 &&  i >= Scnt ) {
                            
                            stave.setMeasure('');
    //console.log(SysConnect)
                            if (Mi === 0) {
                                SysConnect(3,i-1,i,SM.partName);
                                if(BarLeft){
                                    SysConnect(ConnectorType(BarLeft),i-1,i);
                                }else{
                                     SysConnect(1,i-1,i);
                                }
                                if(BarRight){
                                    SysConnect(ConnectorType(BarRight),i-1,i);
                                }
                            }else{
                                if(BarRight){
                                     SysConnect(ConnectorType(BarRight),i-1,i);
                                }
                                if(BarLeft){
                                     SysConnect(ConnectorType(BarLeft),i-1,i);
                                }else{
                                     SysConnect(1,i-1,i);
                                }
                            }
                            
                            
                    } else if (staffCount > 2 && Scnt+staffCount-1 == i ) {
                            if (Mi === 0) {
                                system.addConnector('bracket');if(BarLeft){ 
                                    system.addConnector(ConnectorType(BarLeft));
                                }else{
                                    system.addConnector(1);
                                }
                            }
                            if(BarRight){ 
                                system.addConnector(ConnectorType(BarRight));
                            }else{
                                system.addConnector(0);
                            }
                    }
                    
                }
                

                // 6️⃣ Click → PlayFromBar
                (function(barIndex, sys){
                    if(sys.partStaves && sys.partStaves.length){
                        sys.partStaves.forEach(function(st){
                            if(st.el){
                                st.el.setAttribute('data-bar', barIndex + 1);
                                st.el.addEventListener('click', function(){
                                    if(HMAPI.playFromBar) HMAPI.playFromBar(barIndex + 1);
                                });
                            }
                        });
                    }
                })(Mi, system);
                
              //  vf.getContext().scale(0,0,24,24);
                 vf.draw();
           console.log(vf)

                // Preserve original-measure geometry for playback cursor mapping.
                var cursorStave = system.partStaves[0];
                var measureData = canonicalMeasures[Mi] || null;
                var measureDuration = measureData ? Number(measureData.durationQuarter) : 0;
                var measureStartX = (cursorStave && typeof cursorStave.getNoteStartX === "function")
                    ? cursorStave.getNoteStartX() : (cursorStave.x + 8);
                var measureEndX = (cursorStave && typeof cursorStave.getNoteEndX === "function")
                    ? cursorStave.getNoteEndX() : (cursorStave.endX - 8);
                if (!isFinite(measureStartX)) measureStartX = cursorStave.x + 8;
                if (!isFinite(measureEndX) || measureEndX <= measureStartX) {
                    measureStartX = cursorStave.x;
                    measureEndX = cursorStave.endX;
                }
                if (!isFinite(measureDuration) || measureDuration < 0) measureDuration = 0;
                playbackMeasureLayouts.push({
                    measureIndex: Mi,
                    startQuarter: playbackSourceBeat,
                    durationQuarter: measureDuration,
                    startX: measureStartX,
                    endX: measureEndX
                });
                playbackSourceBeat += measureDuration;

                // 7️⃣ بروزرسانی Cursor X و Resize Context
                xS = system.partStaves[0].endX;
                
                var LY = system.lastY;
                vf.context.resize(   (xS + 30) * Sc,   system.lastY);
            
                /// score Size
                var STF = document.querySelector('#staff-' + Sid);
                STF.style.width = (xS * Sc) + 'px';

            //    if(Mi==2)break;
            }

            
            //////  connector
            function SysConnect(type,top,bot,text){
                var Connector = system.factory.StaveConnector({
                        topStave: system.partStaves[top],
                        bottomStave: system.partStaves[bot]
                    });
                Connector.setText(text);
                Connector.setType(type);
            }

            //////  tie
            if (pendingTie && pendingTie.length) {
                for (var ti = 0; ti < pendingTie.length; ti++) {
                    var T = pendingTie[ti];console.log("tttsss",Vid(T.s),"ttteeeee",vf.StaveTie);
                    if (T.s && T.e) {
                        vf.StaveTie({
                            from: Vid(T.s),
                            to: Vid(T.e),
                            first_indices: [0, 1],
                            last_indices: [0, 1],
                        });
                    }
                }
            }
        };

        function ClefExp(sign,line) {
            switch (sign.textContent+line.textContent) {
                case 'G2':return 'treble';break;
                case 'C3':return 'alto';break;
                case 'G4':return 'tenor';break;
                case 'F4':return 'bass';break;
                case 'percussion': return 'percussion';break;
            };
        }

        var pendingTie = null;
        var openTie = null;
        var chordTie = null;
        
        function ExtNote(Notes,Clef,Nid) {
            
            var NId = 'p'+Nid.p+'s'+Nid.s+'m'+Nid.m+'v'+Nid.v;
            var NID;
            var output = [];
            var beamGroup = null;
            var chordBuf = null;
            var tupletBuf = null;
            var tupletBuf = null;
            
            
            
            
            function CheckArt(sn,art,ind) {
                for (var ai = 0; ai < art.length; ai++) {
                    var ArtPos = 'above' ;
                    if(art[ai].pos){ArtPos = CheckArtPos(art[ai].pos)}
                    sn[0].addModifier(new VF.Articulation(CheckArtNote(art[ai].art)).setPosition(ArtPos), 0);
                //  sn[0].addModifier(vf.Articulation({ type: CheckArtNote(art[ai].art) , position: ArtPos }) ,ind);
                }
            }
            
            function CheckAcc(sn,acc,ind) {
                for (var ai = 0; ai < acc.length; ai++) {
                //  sn[0].addModifier(new vf.Accidental(CheckAccNote(acc[ai])),ind);
                    sn[0].addModifier(vf.Accidental({ type: CheckAccNote(acc[ai]) }),ind);
                }
            }    

            function flushChord() {
                if (!chordBuf) return;

                var CNkeys = '';
                var dur  = chordBuf.dur;
                var CNotes = chordBuf.cn;
                var stem = CNotes[0].stem || undefined;
                NID = NId+'n'+chordBuf.in;
                
                for (var Ci = 0; Ci < CNotes.length; Ci++) {
                    
                    
                if (CNotes[Ci].tie) {
                    
                    if (CNotes[Ci].tie.e) {
                        if (chordTie) {
                            chordTie.e = [NID];
                            chordTie.ei = 0;
                            pendingTie.push(chordTie);
                            chordTie = null;
                        }
                    }

                    if (CNotes[Ci].tie.s) { console.log("No88888888888888888888888888te",CNotes[Ci]); 
                        if(!pendingTie){
                            pendingTie = [];
                        }
                        if (chordTie) {
                            pendingTie.push(chordTie);
                        }
                        chordTie = { s: [NID], si:0 };
                    }
                }
                    
                    CNkeys += CNotes[Ci].name + CNotes[Ci].key + ' ';
                }
                
                
                // ---------- Chord Option ----------
                var NotOPT = 'id="'+NID+'",';
                var sn = score.notes('(' + CNkeys + ')/' + dur+' ['+NotOPT+']', { clef: chordBuf.clef , stem: stem });

                // ------------- articulations ---------------
                for (var Ci = 0; Ci < CNotes.length; Ci++) {
                    var acc = CNotes[Ci].articulations;
                    if (acc && acc.length) {
                        CheckArt(sn,acc,Ci);
                    }
                }
                
                // ------------- accidental ---------------
                for (var Ci = 0; Ci < CNotes.length; Ci++) {
                    var acc = CNotes[Ci].accidental;
                    if (acc && acc.length) {
                        CheckAcc(sn,acc,Ci);
                    }
                }
                
                // ------------- beam ---------------
                var beamInfo = chordBuf.beam || null;
                var tupletInfo = chordBuf.tuplet || null;

                chordBuf = null;
                return { sn: sn, beam: beamInfo,tuplet:tupletInfo };
                
            }
            
            function flushTuplet() {
                if (!tupletBuf || !tupletBuf.notes.length) {
                    tupletBuf = null;
                    return;
                }

                var TG = null;
                for (var Ti = 0; Ti < tupletBuf.notes.length; Ti++) {
                    if(TG !=null){ TG = TG.concat(tupletBuf.notes[Ti]);
                    }else{
                        TG = tupletBuf.notes[Ti];
                    }
                }

                var t = score.tuplet(TG, {
                    num_notes: tupletBuf.actual || 3,
                    notes_occupied: tupletBuf.normal || 2,
                    bracket: tupletBuf.bracket !== false
                });

                if (tupletBuf.beam) {
                    output.push(score.beam(t));

                } else {
                    output.push(t);

                }
                
               // tupletBuf.active = false;
                tupletBuf = null;
                return;
            }
            
            function ChekBeam(sn,beam,isRest) {
                
                if (isRest && beamGroup) {
                    beamGroup.push(sn);
                    return;
                }
    
                if (!beam || !beam.length) {
                    output.push(sn);
                    return;
                }
                
                var type = beam[0].type;
                
                if (type === "begin") {
                    beamGroup = [sn];
                }else if (type === "continue") {
                    if (!beamGroup) beamGroup = [];
                    beamGroup.push(sn);
                }else if (type === "end") {
                    if (!beamGroup) beamGroup = [];
                    beamGroup.push(sn);
        
                    var BG = null;
                    for (var Bi = 0; Bi < beamGroup.length; Bi++) {
                        if(BG !=null){ BG = BG.concat(beamGroup[Bi]);
                        }else{
                            BG = beamGroup[Bi];
                        }
                    }
                    
                    var beamedNotes = score.beam(BG);

                    output.push(beamedNotes);
                    beamGroup = null;
                }
            }
            
            function pushNote(sn, beam, tuplet,type) {
                if (N.tie) {
                    
                    if (N.tie.e) {
                        if (openTie) {
                            openTie.e = [NID];
                            openTie.ei = 0;
                            pendingTie.push(openTie);
                            openTie = null;
                        }
                    }

                    if (N.tie.s) {
                        if(!pendingTie){
                            pendingTie = [];
                        }
                        if (openTie) {
                            pendingTie.push(openTie);
                        }
                        openTie = { s: [NID], si:0 };
                    }
                }

                // ---- TUPLET ----
                if (tupletBuf && tupletBuf.active) {
                    tupletBuf.notes.push(sn);
                    if(beam){tupletBuf.beam = true;}
                        chordBuf = null;
                    if (tuplet && tuplet.type === 'stop') {
                        flushTuplet();
                        tupletBuf = null;
                    }
                    return;
                }
                
                
                if (beamGroup && beamGroup.length && type === "rest") {
                    ChekBeam(sn, [{type: 'continue'}], true);
                    return;
                }else if ( type === "rest") {
                    output.push(sn);
                    return;
                } else {
                    ChekBeam(sn, beam, '');
                    return;
                }
            }
            
            for (var i = 0; i < Notes.length; i++) {
                var N = Notes[i];
                NID = NId+'n'+i;
                
                // ============ TUPLET START ============
                if (N.tuplet && N.tuplet.type === "start") {
                    if (!tupletBuf) {
                        tupletBuf = {
                            notes: [],
                            actual: N.tuplet.actual,
                            normal: N.tuplet.normal,
                            bracket: N.tuplet.bracket,
                            active : true
                        };
                    }
                }
                
                // ================= REST =================
                if (N.type === "rest") {
                    
                    // ---------- Note Option ----------
                    var restId = ' [id="'+NID+'"]';

                    var sn = score.notes("B4/"+NoteType(N.len)+"/r"+restId);
                    if(N.dots){ApplyDotRest(sn,N.dots);}
                    
                    pushNote(sn, null, N.tuplet,"rest");
                    
                    continue;
                }
        
                // ================= NOTE =================
                var key = N.key;
                var name = N.name;
                var dur = ApplyDot(NoteType(N.len), N.dots);
                //var accidental = '';
                //if (N.note.indexOf("#") !== -1) accidental = new VF.Accidental("#");
                //else if (N.note.indexOf("b") !== -1) accidental = new VF.Accidental("b"); 
        
                // ---------- CHORD CONTINUE ----------
                if (N.chord) {
                    if (chordBuf) {
                        chordBuf.cn.push(N);
                    }
                    
                    var next = Notes[i + 1];
                    if (!next || !next.chord) {
                        // ---------- Create Chord ----------
                        chordBuf.in=i;
                        var closedChord = flushChord();
                        if (closedChord) {
                            pushNote(
                                closedChord.sn,
                                closedChord.beam,
                                closedChord.tuplet,
                                "chord"
                            );
                        }
                    }
                    continue;
                }
            
                // ---------- NEW chord BASE NOTE ----------
                var next = Notes[i + 1];
                if (next && next.chord) {
                    var NCtuplet = null;
                    if (N.tuplet && N.tuplet.type){NCtuplet = N.tuplet;}
                    chordBuf = {
                        cn: [N],
                        dur: dur,
                        clef: Clef,
                        beam: N.beam || null,
                        tuplet: NCtuplet
                    };
                    continue;
                }

                // ---------- Single note ----------
                var Note = name + N.key + "/" +dur;

                // ---------- Note Option ----------
                var NotOPT = 'id="'+NID+'",';
                if(N.stem) NotOPT += 'stem = "'+N.stem+'"';
                Note +=' ['+NotOPT+']';

                var sn = score.notes(Note,{clef: Clef});
    //console.log(Note); 
                
                // ------------- articulations ---------------
                if(N.articulations && N.articulations.length){
                    CheckArt(sn,N.articulations,0);
                }
                
                // ---------- accidentals
                if(N.accidental && N.accidental.length){
                    CheckAcc(sn,N.accidental,0);
                }
                pushNote(sn, N.beam, N.tuplet,"note");
            }
            
            // ---------- FINAL FLUSH ----------
            flushTuplet();

            var QV = null;
            for (var si = 0; si < output.length; si++) {
                if(QV !=null){ QV = QV.concat(output[si]);
                }else{
                    QV = output[si];
                }
            }
            
            var v = voice(QV).setStrict(false); //,{time: ExtMsuTime(Notes)};
                                        
            formatter = vf.Formatter();
            var VWidth =  formatter.preCalculateMinTotalWidth([v]);

            return {v:v,tie:pendingTie,w:VWidth};

        }         

    function ApplyDotRest(sn, dots) {
        if (!dots) return ;
        for (var i = 0; i < dots; i++){
            sn[0].addModifier(new VF.Dot(), 0);
        }
    }
    
    function ApplyDot(dur, dots) {
        if (!dots) return dur;
        var s = dur;
        for (var i = 0; i < dots; i++) s += '.';
        return s;
    }
        
    function RestType(type) {
        switch (type) {
            case 'whole':return 'B4/1/r';
            case 'half':return 'B4/2/r';
            case 'quarter':return 'B4/4/r';
            case 'eighth':return 'B4/8/r';
            case '16th':return 'B4/16/r';
        };
    }    

    function NoteType(type) {
        switch (type) {
            case 'whole':   return 'w';
            case 'half':    return 'h';
            case 'quarter': return 'q';
            case 'eighth':  return '8';
            case '16th':    return '16';
            default:        return 'q';
        };
    }
    
    function CheckArtNote(art) {                 

        switch (art) {
            case 'staccato':        return 'a.';
            case 'accent':          return 'a>';
            case 'strong-accent':   return 'a>';
            case 'tenuto':          return 'a-';
            case 'staccatissimo':   return 'a|';
            case 'spiccato':        return 'av';
            case 'marcato':         return 'a^';
            case 'up-bow':          return 'a|';
            case 'down-bow':        return 'am';
            case 'fermata':         return 'a@a';
            case 'inverted-fermata':return 'a@u';
            default:                return 'a.';
        };
    }
    
    function CheckArtPos(artpos) {          

        switch (artpos) {
            case 'upright':   return 'above';
            case 'inverted':   return 'below';
            default:           return 'above';
        };
    }
    
    function CheckAccNote(accidental) {                 

        switch (accidental) {
            case 'natural':         return 'n';
            case 'sharp':           return '#';
            case 'sharp-sharp':     return '##';
            case 'double-sharp':    return '##';
            case 'flat':            return 'b';
            case 'flat-flat':       return 'bb';
            case 'sori':            return 'o';
            case 'koron':           return 'k';
            default:                return 'n';
        };
    }
    
    function NoteFer(fer) {   const Notations = fer.querySelector("notations");
        if(fer.querySelector("fermata")){
            return 'stem="'+stm.querySelector("stem").textContent+'",';
        }
    }  
 
    function NoteFinger(n) {
        if(n.querySelector("fingering")){
            const placement = n.querySelector("fingering").getAttribute("placement");let pos='';
            if(placement){
                switch (placement) {
                    case 'above': pos = '.above';break;
                    case 'below': pos = '.below';break;
                }
            }else{
                pos = '';     
            }console.log(placement, pos);
            return 'fingerings="'+n.querySelector("fingering").textContent+pos+'",'; // option .above
        }
    }
    
    function CheckFinger(system,Notes){
       
        for (const [i,not] of Notes.entries()){
         
            if(Notes[i].querySelector("fingering")){

                const finger = Notes[i].querySelector("fingering").textContent;
                if(finger != null){
                     system.partVoices[0].tickables[i].addModifier(vf.Annotation({text: finger, vJustify: 'top'}).setFont('time',11, 'bold'));  // above or top //.setStyle({ fillStyle: '#0F0' })
                }
            }
       } 
    }
    
    function ConnectorType(t) {
        switch (t) {
         //   case 1:return 1;
        //    case '2':return '2';
            case 3:return 6;
            case 4:return 5;
            case 5:return 6;
        };
    }
    
        
    function ConnectorType1(style,loc) {
        switch (barstyle+'|'+repeat) {
                case 'light-light|':return 'thinDouble';break;
                case 'light-heavy|':return 'boldDoubleRight';break;
                case 'heavy-light|forward':return 'boldDoubleLeft';break;
                case 'light-heavy|backward':return 'boldDoubleRight';break;
                case 'none|':return 'none';break;
                default :return '1';break;
        };
    }
            
        function BarLineCon(barstyle,repeat) {
            switch (barstyle+'|'+repeat) {
                case 'light-light|':return 2;break;
                case 'light-heavy|':return 3;break;
                case 'heavy-light|forward':return 4;break;
                case 'light-heavy|backward':return 5;break;
                case 'none|':return 7;break;
                default :return '1';break;
            };
        }
        
    function ListenElm(elm) {
    }
    
})(HMAPI);

// =============================
//   VexFlow
// + Measure Model
// + Repeat Support
// =============================

(function(HMAPI){
    
    // Initialize the independent playback cursor from the VexFlow rendering scope.
    // Keeping this API beside HMAPI.VexFlow guarantees it exists when the async
    // MusicXML load callback invokes the renderer.
    HMAPI.initScorePlaybackCursor = function(Sid, measureLayouts, scale) {
        var staff = document.getElementById("staff-" + Sid);
        if (!staff) return;

        var previous = staff.querySelector(".scorika-playback-cursor");
        if (previous && previous.parentNode) previous.parentNode.removeChild(previous);

        staff.style.position = "relative";
        var cursor = document.createElement("div");
        cursor.className = "scorika-playback-cursor";
        cursor.style.position = "absolute";
        cursor.style.top = "0";
        cursor.style.bottom = "0";
        cursor.style.width = "2px";
        cursor.style.marginLeft = "-1px";
        cursor.style.background = "#2196F3";
        cursor.style.boxShadow = "0 0 3px rgba(33,150,243,.65)";
        cursor.style.pointerEvents = "none";
        cursor.style.zIndex = "30";
        cursor.style.display = "none";
        staff.appendChild(cursor);

        window.__scorikaScorePlaybackLayout = {
            staffId: Sid,
            scale: Number(scale) || 1,
            measures: measureLayouts || []
        };
        window.__scorikaScorePlaybackCursor = cursor;
        window.__scorikaScorePlaybackLastMeasure = null;
        window.__scorikaScorePlaybackLastAutoX = null;
    };

    HMAPI.VexFlow = function(Sid, callback){

        var tmp = HMAPI.tmp;
        var STF = tmp[Sid].Staff;    
        var scale = 0.85;

        /* global VexFlow */
        //VF.loadFonts('Bravura', 'Academico').then(() => {
            //VF.setFonts('Bravura', 'Academico');
            var { Factory,Registry,StaveNote } = VF;  
            vf = new Factory({
                renderer: { elementId: STF, backend: 2, width: 350 * scale, height: 250 * scale}, // backend [svg,canvas]
            });

            score = vf.EasyScore();
            voice = score.voice.bind(score);
            notes = score.notes.bind(score);
            beam = score.beam.bind(score);

            Song = []; // Clear Last Song
            tmp[Sid].Not_len = 0;  // Clear Note lean
            
            var RS = new Registry();
            Registry.enableDefaultRegistry(RS);
            
            window.__scorikaPlaybackMeasureLayouts = [];
            HMAPI.StaffPrint(Sid,vf,RS,scale);
            
            vf.getContext().scale(scale, scale);

            // Keep the playback marker outside VexFlow's notation SVG.
            HMAPI.initScorePlaybackCursor(
                Sid,
                window.__scorikaPlaybackMeasureLayouts || [],
                scale
            );

        //});
        
        HMAPI.Editor.bindWhenReady(Sid);
            
    };
    
    function applyScale(vf, w, h, sc){
      vf.context.resize(w, h);
      vf.context.scale(sc, sc);
    }

})(HMAPI);


/////////////////////////
//    Editor For Stave
/////////////////////////

if (typeof HMAPI === 'undefined') HMAPI = {};
if (typeof HMAPI.Editor === 'undefined') HMAPI.Editor = {};

(function(HMAPI){
    
    var Editor = HMAPI.Editor;

    Editor.loadStave = function (Sid) {

        const STF = document.querySelector('#staff-' + Sid);
        if (!STF) return;
        
        Editor._cleanupSVG(STF);
        
        const svg = STF.querySelector('svg');
        if (!svg) return;
    
        // فعال‌سازی interaction
        svg.style.pointerEvents = 'all';
    
        // ❗ جلوگیری از دوباره bind شدن
        if (svg.dataset.editorBound === "1") return;
        svg.dataset.editorBound = "1";
    
        const Stavs = STF.querySelectorAll(".vf-stave");
        const Notes = STF.querySelectorAll(".vf-stavenote");
    
        Stavs.forEach(stave => {
    
            stave.addEventListener('pointerenter', function(){
                colorize(this, 'red');
            });
    
            stave.addEventListener('pointerleave', function(){
                colorize(this, '#000');
            });
    
            stave.addEventListener('click', function(){
                colorize(this, 'green');
            });
        });
    
        Notes.forEach(note => {
    
            note.addEventListener('pointerenter', function(){
                colorize(this, 'red');
            });
    
            note.addEventListener('pointerleave', function(){
                colorize(this, '#000');
            });
    
            note.addEventListener('click', function(){
    
                colorize(this, 'green');
    
                const id = this.getAttribute('id');
                if (!id) return;
    
                const NowNote = id.split('-n')[1];
                HMAPI.Player.Pause(Sid);
    
                for (let i = 0; i < HMAPI.tmp[Sid].Song.length; i++) {
                    if (HMAPI.tmp[Sid].Song[i][0] == NowNote) {
                        HMAPI.tmp[Sid].NowNote = i;
                        break;
                    }
                }
    
                HMAPI.Player.resume(Sid);
            });
        });
    };

    Editor._cleanupSVG = function (STF) {
    
        const svg = STF.querySelector('svg');
        if (!svg) return;
    
        svg.querySelectorAll('rect').forEach(r => {
            if (r.getAttribute('opacity') === '0') {
                r.style.pointerEvents = 'none';
            }
        });
    };

    function colorize(group, color){
        group.querySelectorAll('path, line, rect, text').forEach(el => {
            if (el.style) {
                el.style.fill = color;
                el.style.stroke = color;
            }
        });
    }

    /*
 
    
    Editor.loadStave = function(Sid) {
    


         

    /*
        STF.addEventListener('mousemove', (ev) => {
        //
        });
        
    */

    /*
       
              
            stave.addEventListener("click", function (e) {
                this.setAttribute("fill", "green");
                this.setAttribute("stroke", "green");
                
              console.log(this.className); // logs the className of my_element
              console.log(e.currentTarget === this); // logs `true`
            });
        
        
    }
        
    for (const [i,note] of Notes.entries()){
        
        console.log('ffffffffff');
         
            note.addEventListener('mouseover', function (e){
                this.setAttribute("fill", "red");
                this.setAttribute("stroke", "red");
      
            });
            
            note.addEventListener('mouseout', function (e){
                this.setAttribute("fill", "#000");
                this.setAttribute("stroke", "#000");
      
            });
            
            note.addEventListener('mouseleave', function (e){
                this.setAttribute("fill", "#000");
                this.setAttribute("stroke", "#000");
      
            });
             
            note.addEventListener("click", function (e) {
                this.setAttribute("fill", "green");
                this.setAttribute("stroke", "green");
                
                const NowNote = this.getAttribute("id").split('-n')[1];
                Player.Pause(Sid);
                for(var i = 0 ; i <  tmp[Sid].Song.length; i ++) {
                   
                    if(tmp[Sid].Song[i][0] == NowNote){ tmp[Sid].NowNote = i;break;}
                }
                Player.resume(Sid);
                
        //      console.log(this.className); // logs the className of my_element
        //      console.log(e.currentTarget === this); // logs `true`
            });
    }    
    
        




    /*
        const xmlhttp = new XMLHttpRequest();
    //    tmp[Sid].STV = 
    //  xmlhttp.onload = render;
        xmlhttp.onreadystatechange = render;
        xmlhttp.open('GET', file, true);
        xmlhttp.send();
        STF_id = tmp[Sid].staff;
       */



})(HMAPI);

HMAPI.Editor._observers = HMAPI.Editor._observers || {};

HMAPI.Editor.bindWhenReady = function(Sid,SxW){

    const STF = document.querySelector('#staff-' + Sid);
    if (!STF) return;

    // اگر قبلاً observer داشت → پاکش کن
    if (HMAPI.Editor._observers[Sid]) {
        HMAPI.Editor._observers[Sid].disconnect();
        delete HMAPI.Editor._observers[Sid];
    }

    // اگر همین الان SVG حاضر است
    if (STF.querySelector('svg .vf-stavenote, svg .vf-stave')) {
        HMAPI.Editor.loadStave(Sid);
        return;
    }

    // Observer جدید
    const observer = new MutationObserver(function () {

        if (STF.querySelector('svg .vf-stavenote, svg .vf-stave')) {
            observer.disconnect();
            delete HMAPI.Editor._observers[Sid];
            HMAPI.Editor.loadStave(Sid);
        }
    });

    observer.observe(STF, {
        childList: true,
        subtree: true
    });

    HMAPI.Editor._observers[Sid] = observer;
};

/*
(function(HMAPI){

    HMAPI.parseMusicXML = function(xml, callback){

    
        // ============================
        // Time signature
        // ============================
        for(var p=0; p<partsXml.length; p++){
            var partXml = partsXml[p];
            var partId = p+1;
    
            // ============================
            // Instrument detection
            // ============================
            var instrument = {};
            var scorePart = null;
            var scoreParts = xml.querySelectorAll("score-part");
            for (var s = 0; s < scoreParts.length; s++) {
                if (scoreParts[s].getAttribute("id") === partXml.getAttribute("id")) {
                    scorePart = scoreParts[s];
                    break;
                }
            }
            if (scorePart) {
                var scoreInstr = scorePart.querySelector("score-instrument");
                if (scoreInstr) {
                    var nameNode  = scoreInstr.querySelector("instrument-name");
                    var soundNode = scoreInstr.querySelector("instrument-sound");
                    if (nameNode)  instrument.name  = nameNode.textContent;
                    if (soundNode) instrument.sound = soundNode.textContent;
                }
                var midiInstr = scorePart.querySelector("midi-instrument");
                if (midiInstr) {
                    var progNode = midiInstr.querySelector("midi-program");
                    var chanNode = midiInstr.querySelector("midi-channel");
                    if (progNode) instrument.midiProgram = parseInt(progNode.textContent, 10);
                    if (chanNode) instrument.midiChannel = parseInt(chanNode.textContent, 10);
                }
            }
    
            // ============================
            // Part initialization
            // ============================
            var part = { partId: partId, events: [], instrument: instrument };
            song.parts.push(part);
            song.instruments.push(instrument);
    
            // ============================
            // Multi-staff Track initialization
            // ============================
            var stavesCount = 1;
            var firstAttr = partXml.querySelector("measure attributes staves");
            if(firstAttr){
                stavesCount = parseInt(firstAttr.textContent,10) || 1;
            }
    
            var trackStartIndex = song.tracks.length;
            for(var s=0; s<stavesCount; s++){
                song.tracks.push({ id: trackStartIndex+s+1, events: [], instrument: part.instrument, tempo: song.tempo, duration: 0 });
            }
    
            // ============================
            // Track cumulative beats
            // ============================
            var currentBeat = [];
            for(var t=0; t<stavesCount; t++) currentBeat.push(0);
    
            var measures = partXml.querySelectorAll("measure");
            for(var i=0; i<measures.length; i++){
                var m = measures[i];
                if(p===0){
                    song.barMap.push({ bar: i+1, startBeat: Math.max.apply(null, currentBeat) });
                }
    
                var notes = m.querySelectorAll("note");
                for(var j=0; j<notes.length; j++){
                    var n = notes[j];
                    var dur = parseInt(n.querySelector("duration")?.textContent || 1);
    
                    // ============================
                    // Note pitch
                    // ============================
                    var noteName = "";
                    var pitch = n.querySelector("pitch");
                    if(pitch){
                        var step = pitch.querySelector("step")?.textContent;
                        var oct  = pitch.querySelector("octave")?.textContent;
                        noteName = step + oct;
                    }
    
                    // ============================
                    // Determine track by staff
                    // ============================
                    var staffNumNode = n.querySelector("staff");
                    var staffNum = staffNumNode ? parseInt(staffNumNode.textContent,10) : 1;
                    var trackIndex = trackStartIndex + (staffNum-1); 
    
                    // ============================
                    // Use currentBeat[staff] for timing
                    // ============================
                    var beat = currentBeat[staffNum-1];
    
                    // ============================
                    // Rest event
                    // ============================
                    if(n.querySelector("rest")){
                        var restEvent = { type: "rest", startTime: beat, duration: dur/divisions };
                        part.events.push(restEvent);
                        song.tracks[trackIndex].events.push(restEvent);
                        song.tracks[trackIndex].duration += dur/divisions;
    
                        currentBeat[staffNum-1] += dur/divisions;
                        continue;
                    }
    
                    // ============================
                    // Note events
                    // ============================
                    var onEvent = { type:"on", note:noteName, startTime: beat, duration: dur/divisions };
                    var offEvent = { type:"off", note:noteName, startTime: beat + dur/divisions };
    
                    part.events.push(onEvent);
                    part.events.push(offEvent);
    
                    song.tracks[trackIndex].events.push(onEvent);
                    song.tracks[trackIndex].events.push(offEvent);
                    song.tracks[trackIndex].duration += dur/divisions;
    
                    currentBeat[staffNum-1] += dur/divisions;
                }
            }
        }
    
        // ============================
        // Song duration = max of all tracks
        // ============================
        var maxDuration = 0;
        for(var i=0;i<song.tracks.length;i++){
            if(song.tracks[i].duration > maxDuration) maxDuration = song.tracks[i].duration;
        }
        song.duration = maxDuration;
    
        // ============================
        // Callback
        // ============================
        if(callback) callback(song);
    };
    
})(HMAPI);

*/
</script>
<script>
// ===============================
// Scheduler (Transport-aware)
// ===============================
(function(root){

    var S = root.Scheduler = {
        events: [],      // لیست تمام نت‌ها
        lastBeat: 0,     // آخرین بیت پردازش شده

        // -------------------------
        // بارگذاری ترک‌ها
        // -------------------------
        loadTracks: function(tracks){
            S.events = [];

            for(var t=0; t<tracks.length; t++){
                var track = tracks[t];
                if(!track || !track.events) continue;

                for(var i=0; i<track.events.length; i++){
                    var e = track.events[i];

                    // الصاق trackId به event
                    e.trackId = track.id;
                    e.played = false;

                    S.events.push(e);
                }
            }

            // مرتب سازی بر اساس زمان شروع (startTime)
            S.events.sort(function(a,b){
                return a.startTime - b.startTime;
            });

            S.lastBeat = 0;
        },

        // -------------------------
        // ریست کردن Scheduler
        // -------------------------
        reset: function(){
            for(var i=0; i<S.events.length; i++){
                S.events[i].played = false;
            }
            S.lastBeat = 0;
        }
    };

    // -------------------------
    // Tick Scheduler هر 20ms
    // -------------------------
    setInterval(function(){
        if(root.Transport.state !== "play") return;

        var beat = root.Transport.getBeat();

        // محافظت در مقابل عقب رفتن (rewind یا Loop)
        if(beat < S.lastBeat){
            S.lastBeat = beat;
            // ریست نت‌هایی که باید دوباره پخش شوند
            for(var i=0;i<S.events.length;i++){
                if(S.events[i].startTime >= beat){
                    S.events[i].played = false;
                }
            }
            return;
        }

        for(var i=0;i<S.events.length;i++){
            var e = S.events[i];
            if(e.played) continue;
            if(e.startTime > beat) break;

            var trackId = e.trackId || e._trackId;

            if(e.type === "on") {
                // One playback event drives both audio and piano-key visualization.
                root.emit("playbackNoteOn", {
                    note: e.note,
                    trackId: trackId,
                    eventId: e.eventId == null ? null : e.eventId,
                    source: "scheduler"
                });
            }
            if(e.type === "off") {
                root.emit("playbackNoteOff", {
                    note: e.note,
                    trackId: trackId,
                    eventId: e.eventId == null ? null : e.eventId,
                    source: "scheduler"
                });
            }

            e.played = true;
        }

        S.lastBeat = beat;

    }, 20);

})(HMAPI);
</script>
<script>
// Piano playback state is initialized before the controls monitor can start.

// ========================
// Helper
// ========================
function fmt(sec){
    var m = Math.floor(sec/60);
    var s = Math.floor(sec%60);
    return (m<10?'0':'')+m+":"+(s<10?'0':'')+s;
}

// -------------------------
// 🔹 تشخیص نوع نمایش
// -------------------------
function detectDeviceAdvanced() {
    var ua = navigator.userAgent || navigator.vendor || window.opera;
    var width = window.innerWidth || document.documentElement.clientWidth || screen.width;
    var height = window.innerHeight || document.documentElement.clientHeight || screen.height;
    var isTouch = ('ontouchstart' in window) || (navigator.maxTouchPoints && navigator.maxTouchPoints > 0);
    var orientation = (width <= height) ? 'portrait' : 'landscape';
    var type = 'desktop';
    var os = 'unknown';
    var browser = 'unknown';
    var browserVersion = 'unknown';
    var browserMatch;

    // -------- OS Detection --------
    if (/windows phone/i.test(ua)) os = 'Windows Phone';
    else if (/win/i.test(ua)) os = 'Windows';
    else if (/android/i.test(ua)) os = 'Android';
    else if (/ipad|tablet/i.test(ua)) os = 'iPad';
    else if (/iphone/i.test(ua)) os = 'iOS';
    else if (/mac/i.test(ua)) os = 'MacOS';
    else if (/linux/i.test(ua)) os = 'Linux';
    else if (/cros/i.test(ua)) os = 'ChromeOS';

    // -------- Browser Detection --------
    if (/msie\s(\d+)/i.test(ua)) { browser = 'IE'; browserMatch = ua.match(/msie\s(\d+)/i); browserVersion = browserMatch ? browserMatch[1] : 'unknown'; }
    else if (/trident.*rv:(\d+)/i.test(ua)) { browser = 'IE'; browserMatch = ua.match(/trident.*rv:(\d+)/i); browserVersion = browserMatch ? browserMatch[1] : 'unknown'; }
    else if (/edge\/(\d+)/i.test(ua)) { browser = 'Edge'; browserMatch = ua.match(/edge\/(\d+)/i); browserVersion = browserMatch ? browserMatch[1] : 'unknown'; }
    else if (/chrome\/(\d+)/i.test(ua)) { browser = 'Chrome'; browserMatch = ua.match(/chrome\/(\d+)/i); browserVersion = browserMatch ? browserMatch[1] : 'unknown'; }
    else if (/safari\/(\d+)/i.test(ua)) { browser = 'Safari'; browserMatch = ua.match(/version\/(\d+)/i); browserVersion = browserMatch ? browserMatch[1] : 'unknown'; }
    else if (/firefox\/(\d+)/i.test(ua)) { browser = 'Firefox'; browserMatch = ua.match(/firefox\/(\d+)/i); browserVersion = browserMatch ? browserMatch[1] : 'unknown'; }
    else if (/opera|opr/i.test(ua)) { browser = 'Opera'; browserMatch = ua.match(/(opera|opr)\/(\d+)/i); browserVersion = browserMatch ? browserMatch[2] : 'unknown'; }

    // -------- Device Type Detection --------
    if (/smarttv|appletv|googletv|hbbtv|netcast|viera|roku/i.test(ua)) type = 'tv';
    else if (isTouch) {
        if (width < 768) type = 'mobile';
        else if (width >= 768 && width <= 1024) type = 'tablet';
        else type = 'desktop';
    } else type = 'desktop';

    if (type === 'desktop' && isTouch && width <= 1280 && height <= 1280) type = 'tablet';

    return {
        type: type,
        orientation: orientation,
        os: os,
        browser: browser,
        browserVersion: browserVersion,
        touch: isTouch,
        width: width,
        height: height,
        ua: ua
    };
}

// -------------------------
// 🔹 send To SAP
// ------------------------- 
async function sendToSAP(deviceInfo) {
    var Arr_st = [['book','top']];
    await HMAPI.SAP(Arr_st);

    HMAPI.SAPREADY(deviceInfo);

    // --------------------------- Load Default Instrument ---------------------------
    await new Promise(function(resolve, reject) {
        HMAPI.loadInstrument({
            Instrument: "acoustic_grand_piano",
            audioFormat: "ogg",
            soundfontUrl: "/soundfont/"
        }, function(){
            console.log("🎹 Default instrument loaded");
            // ---------- Create Default Track -----------
            var t = HMAPI.createTrack({
            instrument: HMAPI.defaultInstrument
            });
     
            HMAPI.activeTrackId = t.id;
            
            // ---------- Shared piano pointer / glide input ----------
            // Capture on the keyboard container (not an individual key), then
            // hit-test the real element under the pointer on every move.
            function attachPianoGlide(container) {
                if (!container) return;

                var activePointerId = null;
                var activeNote = null;
                var activeKey = null;

                function findKeyAtPoint(x, y) {
                    var target = document.elementFromPoint(x, y);
                    if (!target) return null;

                    var key = target.closest ? target.closest("[data-note]") : null;
                    if (!key || !container.contains(key)) return null;
                    return key;
                }

                function transitionTo(key) {
                    var nextNote = key ? key.getAttribute("data-note") : null;
                    if (key === activeKey) return;

                    if (activeKey) {
                        pianoManualHighlightKeys.delete(activeKey);
                    }
                    if (activeNote !== null) {
                        HMAPI.noteOff(activeNote, null);
                        activeNote = null;
                    }

                    activeKey = key || null;
                    if (activeKey) {
                        activeNote = nextNote;
                        HMAPI.noteOn(activeNote, null);
                        pianoManualHighlightKeys.add(activeKey);
                    }

                    renderPianoPlaybackKeys();
                }

                function releaseActiveNote() {
                    if (activeKey) {
                        pianoManualHighlightKeys.delete(activeKey);
                        activeKey = null;
                    }
                    if (activeNote !== null) {
                        HMAPI.noteOff(activeNote, null);
                        activeNote = null;
                    }
                    renderPianoPlaybackKeys();
                }

                container.addEventListener("pointerdown", function(e) {
                    if (activePointerId !== null) return;
                    if (e.button !== undefined && e.button !== 0) return;

                    var key = findKeyAtPoint(e.clientX, e.clientY);
                    if (!key) return;

                    e.preventDefault();
                    activePointerId = e.pointerId;

                    // Capture on the whole keyboard so pointerup is still
                    // received when the pointer leaves the keyboard bounds.
                    try {
                        container.setPointerCapture(e.pointerId);
                    } catch (error) {}

                    transitionTo(key);
                });

                container.addEventListener("pointermove", function(e) {
                    if (activePointerId === null || e.pointerId !== activePointerId) return;

                    // For a mouse, stop tracking if its primary button is no
                    // longer held. Touch and pen continue until pointerup.
                    if (e.pointerType === "mouse" && (e.buttons & 1) !== 1) {
                        releaseActiveNote();
                        activePointerId = null;
                        return;
                    }

                    e.preventDefault();
                    transitionTo(findKeyAtPoint(e.clientX, e.clientY));
                });

                function finishPointer(e) {
                    if (activePointerId === null) return;
                    if (e && e.pointerId !== activePointerId) return;

                    if (e && e.cancelable) e.preventDefault();
                    releaseActiveNote();

                    var pointerId = activePointerId;
                    activePointerId = null;
                    try {
                        if (container.hasPointerCapture(pointerId)) {
                            container.releasePointerCapture(pointerId);
                        }
                    } catch (error) {}
                }

                container.addEventListener("pointerup", finishPointer);
                container.addEventListener("pointercancel", finishPointer);
                container.addEventListener("lostpointercapture", finishPointer);
            }

            // Both keyboard layouts use the same glide behavior.
            attachPianoGlide(document.getElementById("Piano"));
            attachPianoGlide(document.getElementById("CPiano"));

            resolve();
        }, reject);
    });
}
// ========================
// Main Window Load
// ========================
async function startApp() {
    if(!window.HMAPI){ console.error("HMAPI not loaded!"); return; }

    // -------- مقدار اولیه --------
        var lastDeviceInfo = detectDeviceAdvanced();
        var startupPromise = sendToSAP(lastDeviceInfo).catch(function(err) {
            console.error("Application startup failed", err);
        });
        
    // -------- Event برای تغییر orientation موبایل --------
    var resizeTimer = null;
    window.addEventListener('resize', function() {
        if (resizeTimer) clearTimeout(resizeTimer);
    
        resizeTimer = setTimeout(function () {
            var currentInfo = detectDeviceAdvanced();
    
            if (
                (currentInfo.type === 'mobile' || currentInfo.type === 'tablet') &&
                currentInfo.orientation !== lastDeviceInfo.orientation
            ) {
                console.log("🔄 orientation changed:", currentInfo.orientation);
    
                HMAPI.deviceInfo = currentInfo;
                lastDeviceInfo = currentInfo;
            }
        }, 200);

    });

    var musicXMLSequence = 0;

    HMAPI.MusicXML = async function(callback, isCurrent) {
        const loadId = ++musicXMLSequence;
        const isLoadCurrent = function() {
            return loadId === musicXMLSequence &&
                (typeof isCurrent !== "function" || isCurrent());
        };

        const HSA = '/audio/';
        const tmp = HMAPI.tmp;
        const TMPS = HMAPI.SN.song && HMAPI.SN.song[HMAPI.SN.currentSongId];

        if (!TMPS || !TMPS.id) return null;

        const Sid = TMPS.id;
        const xmlSources = Array.isArray(TMPS.xmls) ? TMPS.xmls : [];
        const xmlFile = xmlSources.find(function(source) {
            return typeof source === "string" && source.trim() !== "";
        });

        if (!xmlFile) {
            throw new Error("Song has no usable MusicXML source in xmls");
        }

        tmp[Sid] = {
            Staff: "staff-" + Sid,
            Xml: HSA + xmlFile
        };

        try {
            const song = await HMAPI.loadMusicXML(
                Sid,
                tmp[Sid].Xml,
                null,
                isLoadCurrent
            );

            // The user may have navigated away or started another score load.
            if (!isLoadCurrent()) return null;

            if (!song || !song.tracks) {
                throw new Error("MusicXML contains no playable tracks");
            }

            // Release previous track audio nodes before replacing the song.
            HMAPI.disposeTracks();
            HMAPI.currentSong = song;

            for (let i = 0; i < song.tracks.length; i++) {
                const sTrack = song.tracks[i];
                let instName = HMAPI.defaultInstrument;
                let program = HMAPI.defaultProgram || 0;
                let inst = null;

                if (sTrack.instrument && sTrack.instrument.midiProgram !== undefined) {
                    program = sTrack.instrument.midiProgram;
                    inst = getInstrumentByProgram(program);
                    if (inst) instName = inst.slug || inst.name;

                    // Wait for each required SoundFont before preparing its track.
                    await new Promise(function(resolve, reject) {
                        HMAPI.loadInstrument({
                            Instrument: instName,
                            audioFormat: "ogg"
                        }, resolve, reject);
                    });

                    // A newer score may have started while this SoundFont loaded.
                    if (!isLoadCurrent()) return null;

                    console.log("🎷 " + (inst ? inst.name : instName) + " loaded!");
                    HMAPI.info("🎷 " + (inst ? inst.name : instName) + " loaded!");
                }

                const track = HMAPI.createTrack({
                    instrument: instName,
                    notes: sTrack.notes || [],
                    midiChannel: sTrack.midiChannel != null ? sTrack.midiChannel :
                        (sTrack.instrument && sTrack.instrument.midiChannel != null
                            ? sTrack.instrument.midiChannel : null),
                    transpose: sTrack.transpose || 0
                });

                track.program = program;
                if (inst && inst.id != null) {
                    track.instrumentId = Number(inst.id);
                    track.instrumentSlug = inst.slug;
                }
                track.sound = instName;
                track.events = sTrack.events || [];
                track.duration = sTrack.duration || 0;
                track.tempo = sTrack.tempo || song.tempo || 120;
                track.beatsPerBar = song.beatsPerBar || 4;
                track.beatType = song.beatType || 4;
            }

            if (!isLoadCurrent()) return null;

            // The piano is routed to Track 1 by default after every score load.
            // Track selection can then redirect manual piano input to another track.
            if (song.tracks.length) {
                const firstSourceTrack = song.tracks[0];
                const firstAudioTrack = HMAPI.Tracks[firstSourceTrack.id || 1];

                if (firstAudioTrack) {
                    HMAPI.setActiveTrack(firstAudioTrack.id);
                    HMAPI.midiProgram = firstAudioTrack.program;
                    HMAPI.selectedInstrumentId = firstAudioTrack.instrumentId ?? null;
                    HMAPI.selectedInstrumentSlug = firstAudioTrack.instrumentSlug || firstAudioTrack.sound;
                }
            }

            // Keep Transport and Track Bar on the same expanded playback timeline.
            HMAPI.Transport.barMap = (song.flatBarMap && song.flatBarMap.length)
                ? song.flatBarMap
                : (song.barMap || []);

            var playbackDuration = Number(song.duration) || 0;
            if (HMAPI.Transport.barMap.length) {
                var lastPlaybackBar = HMAPI.Transport.barMap[HMAPI.Transport.barMap.length - 1];
                var mappedEnd = (Number(lastPlaybackBar.startBeat) || 0) +
                    (Number(lastPlaybackBar.durationBeat) || 0);
                if (isFinite(mappedEnd) && mappedEnd > playbackDuration) {
                    playbackDuration = mappedEnd;
                }
            }

            HMAPI.Transport.setTempo(song.tempo);
            HMAPI.Transport.songDuration = playbackDuration;
            HMAPI.Transport.beatsPerBar = song.beatsPerBar;
            HMAPI.Transport.beatType = song.beatType;

            document.getElementById("tempoValue").textContent = song.tempo;
            document.getElementById("Tempo-control").value = song.tempo;
            document.getElementById("Tempo-value").textContent = song.tempo;
            document.getElementById("tot").innerHTML = fmt(song.duration * 60 / song.tempo);

            HMAPI.Scheduler.loadTracks(song.tracks);
            HMAPI.Transport.pauseBeat = 0;
            HMAPI.Transport.startTime = 0;

            renderControls();
            renderTrackBar();

            // Restart the shared UI monitor after the new song and its Transport are ready.
            startControlsMonitor();

            console.log("🎵 MusicXML initialized");
            console.log("🎛️ Tracks:", HMAPI.Tracks);

            if (typeof callback === "function") callback(song);
            return song;
        } catch (error) {
            if (!isLoadCurrent()) return null;

            console.error("MusicXML initialization failed:", error);
            if (typeof callback === "function") {
                callback(null, error);
                return null;
            }
            throw error;
        }
    };

    function renderControls() {
        
        var song = HMAPI.currentSong;
        
        // --------------------------- Tempo Input UI ---------------------------
        var tempoValue = document.getElementById('tempoValue');
        var TempocontrolValue = document.getElementById('Tempo-control');
        var Tempo_value = document.getElementById("Tempo-value")
        var new_tempo = song.tempo;
        
        function spanClickHandler() {


            // ساخت input number
            var input = document.createElement('input');
            input.type = 'number';
            input.value = new_tempo;
            input.className = 'tempo-input';
            input.min = 10;
            input.max = 320;
        
            // جایگزین کردن span با input
            tempoValue.parentNode.replaceChild(input, tempoValue);
            input.focus();
            input.select();
            
            input.addEventListener('input', function () {
                var val = input.value;
                if (val.length > 3) {
                    val = val.slice(0, 3);
                }
                val = parseInt(val, 10);
                if (!isNaN(val)) {
                    if (val > 320) val = 320;
                    input.value = val;
                }
            });
        
            // فانکشن ذخیره مقدار و برگشت span
            var save = function() {
                new_tempo = parseInt(input.value, 10) || new_tempo;
        
                var span = document.createElement('span');
                span.id = 'tempoValue';
                span.textContent = new_tempo;
                span.style.cursor = 'pointer';
                input.parentNode.replaceChild(span, input);
        
                // دوباره listener اضافه شود
                span.addEventListener('click', spanClickHandler);
                
                 // دوباره listener attach شود
                tempoValue = span; // بروز رسانی reference
                span.addEventListener('click', spanClickHandler);
                // آپدیت تمپو واقعی
                TempocontrolValue.value = new_tempo ;
                Tempo_value.textContent = new_tempo;
                updateTempo(new_tempo);
            };
        
            input.addEventListener('blur', save);
            input.addEventListener('keydown', function(e) {
                if (e.key === 'Enter' || e.keyCode === 13) {
                    input.blur();
                }
            });
        };
        
        tempoValue.addEventListener('click', spanClickHandler);
        
        // --------------------------- Tempo Input Setting ---------------------------

        
        function spanUpdateTempo() {
            var rng_tempo = TempocontrolValue.value;
            new_tempo = rng_tempo;
            Tempo_value.textContent = rng_tempo;
            tempoValue.textContent = rng_tempo;
            updateTempo(rng_tempo);

        }

        TempocontrolValue.addEventListener('input', spanUpdateTempo);
    

    function updateTempo(new_tempo) {
        if(!HMAPI.currentSong) return;

        var tempo = Number(new_tempo);
        if (!isFinite(tempo)) return;
        tempo = Math.max(10, Math.min(320, tempo));

        var currentBeat = HMAPI.Transport.getBeat();
        if (!HMAPI.Transport.setTempo(tempo)) return;

        // Preserve the exact musical position while changing playback speed.
        if (HMAPI.Transport.state === "play") {
            HMAPI.Transport.startTime =
                HMAPI.getAudioCtx().currentTime - (currentBeat * 60 / tempo);
        }

        new_tempo = tempo;
        TempocontrolValue.value = tempo;
        Tempo_value.textContent = tempo;
        tempoValue.textContent = tempo;
        document.getElementById("tot").innerHTML =
            fmt(HMAPI.currentSong.duration * 60 / tempo);
    }

    // --------------------------- Play / Pause ---------------------------
    var playBtn = document.getElementById("playBtn");
    playBtn.onclick = function(){
        HMAPI.resumeAudio();
        switch(HMAPI.Transport.state){
            case "stop":
                HMAPI.Scheduler.reset();
                HMAPI.Transport.play();
                if (window.ScorikaRecordSongPlay) window.ScorikaRecordSongPlay(HMAPI.SN.currentSongId);
                window.ScorikaSetPlaybackButtonIcon(playBtn, true);
            break;
            case "play":
                HMAPI.Transport.pause();
                window.ScorikaSetPlaybackButtonIcon(playBtn, false);
            break;
            case "pause":
                HMAPI.Transport.play();
                if (window.ScorikaRecordSongPlay) window.ScorikaRecordSongPlay(HMAPI.SN.currentSongId);
                window.ScorikaSetPlaybackButtonIcon(playBtn, true);
            break;
        }
    };

    // Space toggles playback globally, except while typing or using another control.
    document.addEventListener("keydown", function(event) {
        var key = event.key || "";
        if (key !== " " && key !== "Spacebar" && event.keyCode !== 32) return;
        if (event.repeat || event.ctrlKey || event.altKey || event.metaKey) return;

        var target = event.target;
        var tagName = target && target.tagName ? target.tagName.toLowerCase() : "";
        if (tagName === "input" || tagName === "textarea" || tagName === "select" ||
            tagName === "button" || tagName === "a" ||
            (target && (target.isContentEditable ||
                (target.closest && target.closest('[contenteditable="true"],button,a,[role="button"]'))))) {
            return;
        }

        if (!HMAPI.currentSong || !HMAPI.Transport || !playBtn) return;

        event.preventDefault();
        playBtn.click();
    });

    // ============================
    // Loop Button & Logic
    // ============================
    
    // تابع کمکی: تبدیل Bar به Beat
    function barToBeat(bar){
        return bar * HMAPI.Transport.beatsPerBar;
    }
    
    var Transport = HMAPI.Transport;
    
    // ============================
    // رویداد کلیک روی دکمه Loop
    // ============================
    
    var loopBtns = document.querySelectorAll(".loopBtn");
    
    function setLoop(active){
        isLoop = active;
        loopBtns.forEach(function(btn){
            btn.classList.toggle('blink-active', active);
            if(btn.id == "loopBtn")btn.classList.toggle('btn-active', active);
        });
    }
    
    loopBtns.forEach(function(loopBtn){
        loopBtn.onclick = function(){
            
            // ----------- Toggle OFF -----------
            if(Transport.loop.enabled){
                Transport.clearLoop();           // خاموش کردن لوپ در Transport
                setLoop(false);
                console.log("🔁 LOOP CLEARED");
                HMAPI.info("🔁 Loop Cleared");
                
                // ریست پروسس بار روی صفر
                loopProgress.style.width = "0%";
                loopProgress.style.left  = "0%";
    
                return;
            }
        
            // ----------- Toggle ON ------------
            var count = parseInt(document.getElementById("loopCount").value, 10);
            // getBar صفرمبناست → برای UI یک واحد جلو می‌بریم
            var currentBar = Transport.getBar() + 1;
            
            var totalBars = Transport.songDuration
                ? Math.floor(Transport.songDuration / Transport.beatsPerBar)
                : Infinity;
                
            var startBar, endBar;
        
            // Rule: count === 0 → لوپ کل آهنگ
            if(count === 0){
                startBar = 0;
                endBar   = totalBars;
            }else{
                if(!count || count < 0) return;
        
                startBar = currentBar;
                endBar   = Math.min(currentBar + count, totalBars);
            }
        
            // ----------- ست کردن Loop در Transport -----------
            // اینجا ما فقط محدوده‌ی لوپ را تنظیم می‌کنیم
            Transport.setLoopBars(startBar, endBar);
            var map = Transport.barMap;
    
            var startBeat = map[startBar]
                ? map[startBar].startBeat
                : 0;
            
            var endBeat = map[endBar]
                ? map[endBar].startBeat
                : Transport.songDuration;
            
            setLoop(true);
            
            console.log(
                "🔁 LOOP Set",
                "bars:", startBar, "→", endBar,
                "beats:", startBeat , "→", endBeat
            );
            HMAPI.info("🔁 Loop Set");
        };
    });
    


    // ============================
    // Loop Progress Overlay
    // ============================
    
    // لایه‌ی مخصوص پروسس بار لوپ
    var loopProgress = document.createElement("div");
    loopProgress.id = "loopProgress";
    loopProgress.style.position = "absolute";
    loopProgress.style.top = "0";
    loopProgress.style.left = "0";
    loopProgress.style.height = "100%";
    loopProgress.style.width = "0%";      // شروع از 0
    loopProgress.style.background = "#4caf50";  // رنگ لوپ (سبز)
    loopProgress.style.opacity = "0.5";   // کمی شفاف
    loopProgress.style.pointerEvents = "none"; // جلوگیری از تداخل با کلیک
    loopProgress.style.transition = "width 0.05s linear"; // حرکت نرم
    
    // اضافه کردن به کانتینر اصلی پروسس بار
    var progressContainer = document.getElementById("progressContainer");
    if(progressContainer) progressContainer.appendChild(loopProgress);
    
    // ============================
    // Update Loop Progress Overlay
    // ============================

    
    // --------------------------- Sustain ---------------------------
    var sustainButtons = [
        document.getElementById("sustainBtn"),
        document.getElementById("synthSustainBtn")
    ].filter(Boolean);

    function syncSustainButtons() {
        var enabled = HMAPI.sustain === true;
        sustainButtons.forEach(function(button) {
            if (button.id === "synthSustainBtn") {
                var stateLabel = button.querySelector(".sustain-state");
                if (stateLabel) stateLabel.textContent = enabled ? "ON" : "OFF";
            }
            // Keep the toolbar button's SVG intact; it is assigned when the button is created.
            button.setAttribute("aria-pressed", enabled ? "true" : "false");
            button.classList.toggle("blink-active", enabled);
            button.classList.toggle("btn-active", enabled);
        });
    }

    function toggleSustain() {
        HMAPI.setSustain(!HMAPI.sustain);
        syncSustainButtons();
    }

    sustainButtons.forEach(function(button) {
        button.onclick = toggleSustain;
    });
    syncSustainButtons();
    
        
    // --------------------------- Progress Bar ---------------------------
    var progressContainer = document.getElementById("progressContainer");
    if (progressContainer) {
        progressContainer.onclick = function(e){
            if(!HMAPI.currentSong) return;
            var rect = this.getBoundingClientRect();
            if (!rect.width) return;
            var pct = Math.max(0, Math.min(1, (e.clientX - rect.left)/rect.width));
            var newBeat = HMAPI.Transport.songDuration * pct;

            // Use the same seek path as score/bar navigation.
            HMAPI.Transport.seekBeat(newBeat);

            if(HMAPI.Transport.state === "stop"){
                HMAPI.Transport.play();
                if (window.ScorikaRecordSongPlay) window.ScorikaRecordSongPlay(HMAPI.SN.currentSongId);
                window.ScorikaSetPlaybackButtonIcon(playBtn, true);
            }
        };
    }


    // Start the shared monitor only once, even when another song is opened.
    startControlsMonitor();

    // --------------------------- Bar Toggle ---------------------------

    var barBtns = document.querySelectorAll(".barToggleBtn");
    barBtns.forEach(function(barBtn){
        barBtn.onclick = function(){
            showBars=!showBars;
            barBtns.forEach(function(btn){
                btn.classList.toggle('blink-active', showBars);
                if(btn.id == "barToggleBtn"){btn.classList.toggle('btn-active', showBars);}
            });
            buildBarMarkers();
        };
    });
    
    };

    await startupPromise;
}

// Start the application after the page and its resources are loaded.
window.addEventListener('load', startApp, { once: true });

// --------------------------- Database Instrument Catalog ---------------------------
    var instrumentImages = {
        acoustic_grand_piano: "/image/grand-piano-icon-2.png",
        violin: "/image/violin-icon-2.png",
        viola: "/image/violin-icon-2.png",
        piccolo: "/image/recorder-icon-2.png",
        flute: "/image/recorder-icon-2.png",
        pan_flute: "/image/recorder-icon-2.png",
        vibraphone: "/image/marimba-icon-2.png",
        marimba: "/image/marimba-icon-2.png",
        xylophone: "/image/xylophone-icon-2.png"
    };

    function createInstrumentButton(item) {
        var button = document.createElement("button");
        var program = item.data && item.data.program ? Number(item.data.program.display_number) : 0;
        var label = item.data && item.data.names && item.data.names.en ? item.data.names.en : item.name;
        button.type = "button";
        button.className = "instrumentBtn icon-btn";
        button.setAttribute("data-instrument-id", String(item.id));
        button.setAttribute("data-sf", item.slug);
        button.setAttribute("data-mn", String(program));
        button.setAttribute("aria-label", label);

        var imageWrap = document.createElement("div");
        imageWrap.className = "ins-bar-item-image";
        var iconWrap = document.createElement("div");
        iconWrap.className = "icon icon-image";
        var imagePath = instrumentImages[item.slug];
        if (imagePath) {
            var image = document.createElement("img");
            image.src = imagePath;
            image.width = 80;
            image.height = 80;
            image.alt = "";
            iconWrap.appendChild(image);
        } else {
            var symbol = document.createElement("span");
            symbol.className = "instrument-generic-icon";
            symbol.textContent = "♪";
            iconWrap.appendChild(symbol);
        }
        imageWrap.appendChild(iconWrap);

        var caption = document.createElement("span");
        caption.className = "icon-btn-label";
        caption.textContent = label;
        button.appendChild(imageWrap);
        button.appendChild(caption);
        button.addEventListener("click", function () { selectDatabaseInstrument(item); });
        return button;
    }

    function selectDatabaseInstrument(item) {
        if (!item || !item.slug || item.id == null) return;
        var program = item.data && item.data.program ? Number(item.data.program.display_number) : 0;
        var label = item.data && item.data.names && item.data.names.en ? item.data.names.en : item.name;

        HMAPI.loadInstrument({Instrument:item.slug, audioFormat:"ogg"}, function(){
            var trackId = HMAPI.activeTrackId || 1;
            var track = HMAPI.Tracks && HMAPI.Tracks[trackId];
            HMAPI.onInstrumentSelect(item.slug);
            if (track) {
                track.instrumentId = Number(item.id);
                track.instrumentSlug = item.slug;
                track.program = program;
            }
            HMAPI.selectedInstrumentId = Number(item.id);
            HMAPI.selectedInstrumentSlug = item.slug;
            HMAPI.midiProgram = String(program);
            updateTrackInstrumentUI(program);
            console.log("🎷 " + label + " loaded!");
            HMAPI.info("🎷 " + label + " loaded!");
        }, function(error) {
            console.error("Instrument selection failed:", error);
            HMAPI.info("Unable to load instrument");
        });
    }

    function renderInstrumentCatalog(items) {
        var list = document.getElementById("instrument-catalog-list");
        var nav = document.getElementById("ins-bar-nav");
        if (!list || !nav) return;
        list.textContent = "";
        nav.textContent = "";

        var melodic = items.filter(function(item) {
            return item && item.data && item.data.type === "melodic" &&
                item.data.program && Number(item.data.program.display_number) >= 1;
        }).slice().sort(function(a, b) {
            return Number(a.data.program.display_number) - Number(b.data.program.display_number);
        });
        melodic.forEach(function(item) { list.appendChild(createInstrumentButton(item)); });

        ["violin", "flute", "acoustic_grand_piano", "marimba", "vibraphone"].forEach(function(slug) {
            var item = HMAPI.SN.instrumentBySlug[slug];
            if (item) nav.appendChild(createInstrumentButton(item));
        });
    }

    HMAPI.SN.loadInstruments(function(error, items) {
        if (error) {
            console.error("Instrument catalog UI was not rendered", error);
            return;
        }
        renderInstrumentCatalog(items);
    });

    // --------------------------- Piano Key Highlights ---------------------------
    // Both piano layouts use MIDI numbers in data-key. This avoids differences
    // between note spellings (C#4 / Db4) and keeps visual state independent of audio.
    // Manual pointer input represents physical key state, not overlapping
    // scheduled voices. A Set makes repeated/duplicate pointer notifications
    // idempotent, so the first key cannot retain a stale highlight.
    // Track manual pointer highlights by the exact DOM key element.
    // This avoids stale pitch-count state when the pointer leaves the first key.
    const pianoManualHighlightKeys = new Set();
    const pianoPlaybackHighlightCounts = new Map();

    function pianoNoteToMidi(noteName) {
        const match = String(noteName || "").trim().match(/^([A-Ga-g])([#b♯♭]{0,2})(-?\d+)$/);
        if (!match) return null;

        const semitones = { C: 0, D: 2, E: 4, F: 5, G: 7, A: 9, B: 11 };
        const accidental = match[2].replace(/♯/g, "#").replace(/♭/g, "b");
        const offset = accidental.split("").reduce((sum, symbol) =>
            sum + (symbol === "#" ? 1 : -1), 0);
        return (Number(match[3]) + 1) * 12 +
            semitones[match[1].toUpperCase()] + offset;
    }

    function setPianoKeyPlaybackState(key, active) {
        key.classList.toggle("active", active);

        const petal = key.querySelector(".petal");
        if (!petal) return;

        if (!petal.dataset.baseFill) {
            petal.dataset.baseFill = petal.getAttribute("fill") || "#fff";
        }

        // CPiano petals always inherit the current user-configured pitch color.
        // This is intentionally independent of the large piano's active-color toggle.
        if (key.closest("#CPiano")) {
            const pitchColor = key.getAttribute("data-color");
            if (active && pitchColor) {
                petal.setAttribute("fill", "var(--note-color-" + pitchColor + ")");
            } else {
                petal.setAttribute("fill", petal.dataset.baseFill);
            }
        } else {
            // Preserve the existing full-size piano active-state behavior.
            petal.setAttribute("fill", active ? "#ffb000" : petal.dataset.baseFill);
        }

        petal.setAttribute("opacity", "1");
    }

    function hasActivePianoPitchClass(counts, pitchClass) {
        for (const [midi, count] of counts) {
            if (count > 0 && ((midi % 12) + 12) % 12 === pitchClass) {
                return true;
            }
        }
        return false;
    }

    function renderPianoPlaybackKeys() {
        const pianoKeys = document.querySelectorAll(
            "#Piano [data-key], #CPiano [data-key]"
        );

        pianoKeys.forEach(function(key) {
            // Derive pitch from the displayed label; do not trust legacy data-key values.
            const midi = pianoNoteToMidi(key.getAttribute("data-note"));
            if (!Number.isFinite(midi)) return;
            if (Number(key.getAttribute("data-key")) !== midi) {
                key.setAttribute("data-key", String(midi));
            }

            const isCircularPianoKey = key.closest("#CPiano") !== null;
            let manualActive;
            let playbackActive;

            if (isCircularPianoKey) {
                // CPiano is a one-octave pitch-class display (C4-B4), so notes
                // in every octave must illuminate the matching pitch class.
                const pitchClass = ((midi % 12) + 12) % 12;
                manualActive = pianoManualHighlightKeys.has(key);
                playbackActive = hasActivePianoPitchClass(pianoPlaybackHighlightCounts, pitchClass);
            } else {
                // The full-size keyboard represents individual MIDI pitches.
                manualActive = pianoManualHighlightKeys.has(key);
                playbackActive = (pianoPlaybackHighlightCounts.get(midi) || 0) > 0;
            }

            setPianoKeyPlaybackState(key, manualActive || playbackActive);
        });
    }

    function updatePianoHighlight(counts, note, isOn) {
        const midi = pianoNoteToMidi(note);
        if (midi === null) return;

        const count = counts.get(midi) || 0;
        const nextCount = Math.max(0, count + (isOn ? 1 : -1));
        if (nextCount) counts.set(midi, nextCount);
        else counts.delete(midi);

        renderPianoPlaybackKeys();
    }

    function clearPianoPlaybackHighlights() {
        pianoPlaybackHighlightCounts.clear();
        renderPianoPlaybackKeys();
    }

    function clearAllPianoHighlights() {
        pianoManualHighlightKeys.clear();
        clearPianoPlaybackHighlights();
    }

    // Follow notes that the audio engine actually starts/stops. This keeps
    // playback highlighting synchronized with audible notes and their track IDs.
    HMAPI.on("noteOn", function(note, trackId) {
        if (trackId == null) return;
        updatePianoHighlight(pianoPlaybackHighlightCounts, note, true);
    });
    HMAPI.on("noteOff", function(note, trackId) {
        if (trackId == null) return;
        updatePianoHighlight(pianoPlaybackHighlightCounts, note, false);
    });

    // Manual pointer highlights are managed by the pointer controller using
    // exact key elements; manual audio events must not mutate visual state.

    HMAPI.on("seek", clearPianoPlaybackHighlights);
    HMAPI.on("stop", clearAllPianoHighlights);
    HMAPI.on("ended", clearAllPianoHighlights);

    // --------------------------- Loop Event ---------------------------
    HMAPI.on("loop", function(e){
        // e.toBar = Bar شروع لوپ
        // e.fromBar = Bar انتهای لوپ
        // این Event می‌تواند توسط Note Scheduler یا UI گوش داده شود
        console.log("LOOP EVENT:", e.fromBar, "→", e.toBar);
        // اگر Scheduler داخلی داری، اینجا می‌توانی نت‌ها را Reset کنی
        HMAPI.emit && HMAPI.emit("seek", {bar: e.toBar});
    });




    function toggleCollapse(el,btn) {
        if (!el) return;
        
        var isOpen = el._isOpen !== false;
        
        if (isOpen) {
            btn.classList.remove('btn-active');
            el._fullHeight = el.scrollHeight;
            el.style.height = el._fullHeight + 'px';
    
            // force reflow
            el.offsetHeight;
    
            el.style.height = '0px';
            el._isOpen = false;
        
          //  el.classList.remove('vis-none');
        } else {
            btn.classList.add('btn-active');
            var h = el._fullHeight || el.scrollHeight;
            el.style.height = h + 'px';
    
            el.addEventListener('transitionend', function handler() {
                el.style.height = 'auto';
                el.removeEventListener('transitionend', handler);
            });

        el._isOpen = true;
          //  el.classList.add('vis-none');
        }
    }

// ========================
// Progress & Bar Markers
// ========================
var showBars = false;

// Separate overlay cursor driven by the same Transport clock as audio playback.
HMAPI.initScorePlaybackCursor = function(Sid, measureLayouts, scale) {
    var staff = document.getElementById("staff-" + Sid);
    if (!staff) return;

    var previous = staff.querySelector(".scorika-playback-cursor");
    if (previous && previous.parentNode) previous.parentNode.removeChild(previous);

    staff.style.position = "relative";
    var cursor = document.createElement("div");
    cursor.className = "scorika-playback-cursor";
    cursor.style.position = "absolute";
    cursor.style.top = "0";
    cursor.style.bottom = "0";
    cursor.style.width = "2px";
    cursor.style.marginLeft = "-1px";
    cursor.style.background = "#2196F3";
    cursor.style.boxShadow = "0 0 3px rgba(33,150,243,.65)";
    cursor.style.pointerEvents = "none";
    cursor.style.zIndex = "30";
    cursor.style.display = "none";
    staff.appendChild(cursor);

    window.__scorikaScorePlaybackLayout = {
        staffId: Sid,
        scale: Number(scale) || 1,
        measures: measureLayouts || []
    };
    window.__scorikaScorePlaybackCursor = cursor;
    window.__scorikaScorePlaybackLastMeasure = null;
    window.__scorikaScorePlaybackLastAutoX = null;
};

function updateScorePlaybackCursor(beat) {
    var layout = window.__scorikaScorePlaybackLayout;
    var cursor = window.__scorikaScorePlaybackCursor;
    if (!layout || !cursor || !isFinite(beat)) return;

    var transport = HMAPI.Transport;
    var barMap = transport && transport.barMap ? transport.barMap : [];
    if (!barMap.length || !layout.measures.length) {
        cursor.style.display = "none";
        return;
    }

    var activeBar = null;
    for (var i = barMap.length - 1; i >= 0; i--) {
        var candidate = barMap[i];
        var startBeat = Number(candidate.startBeat) || 0;
        var durationBeat = Number(candidate.durationBeat) || 0;
        if (beat >= startBeat && (durationBeat <= 0 || beat < startBeat + durationBeat)) {
            activeBar = candidate;
            break;
        }
    }
    if (!activeBar) {
        activeBar = beat < (Number(barMap[0].startBeat) || 0)
            ? barMap[0]
            : barMap[barMap.length - 1];
    }

    var measureIndex = Number(activeBar.measureIndex);
    if (!isFinite(measureIndex)) measureIndex = Number(activeBar.bar) - 1;

    var measureLayout = null;
    for (var m = 0; m < layout.measures.length; m++) {
        if (layout.measures[m].measureIndex === measureIndex) {
            measureLayout = layout.measures[m];
            break;
        }
    }
    if (!measureLayout) return;

    var barStart = Number(activeBar.startBeat) || 0;
    var barDuration = Number(activeBar.durationBeat) || measureLayout.durationQuarter;
    var fraction = barDuration > 0 ? (beat - barStart) / barDuration : 0;
    fraction = Math.max(0, Math.min(1, fraction));

    var x = measureLayout.startX +
        (measureLayout.endX - measureLayout.startX) * fraction;
    var cursorX = x * layout.scale;
    cursor.style.left = cursorX + "px";
    cursor.style.display = "block";

    // Keep the active notation in view, including backward jumps caused by repeats.
    var staff = document.getElementById("staff-" + layout.staffId);
    var viewport = staff && staff.parentNode;
    if (!viewport || !viewport.clientWidth || viewport.scrollWidth <= viewport.clientWidth) return;

    var width = viewport.clientWidth;
    var left = viewport.scrollLeft;
    var outsideSafeArea = cursorX < left + width * 0.12 ||
        cursorX > left + width * 0.78;
    var measureChanged = window.__scorikaScorePlaybackLastMeasure !== measureIndex;
    var lastAutoX = window.__scorikaScorePlaybackLastAutoX;
    if (outsideSafeArea && (measureChanged || lastAutoX === null ||
        Math.abs(cursorX - lastAutoX) > width * 0.35)) {
        viewport.scrollLeft = Math.max(0, Math.min(
            cursorX - width * 0.65,
            viewport.scrollWidth - width
        ));
        window.__scorikaScorePlaybackLastAutoX = cursorX;
    }
    window.__scorikaScorePlaybackLastMeasure = measureIndex;
};

function updateProgress(){
    if(!HMAPI.currentSong || !HMAPI.Transport) return;

    var transport = HMAPI.Transport;
    var beat = Number(transport.getBeat());
    if(!isFinite(beat)) return;

    updateScorePlaybackCursor(beat);

    // Calculate against the full playback timeline, including repeated measures.
    var map = transport.barMap || [];
    var duration = Number(transport.songDuration) || 0;
    if(map.length) {
        var lastBar = map[map.length - 1];
        var mappedDuration = (Number(lastBar.startBeat) || 0) +
            (Number(lastBar.durationBeat) || 0);
        if(isFinite(mappedDuration) && mappedDuration > duration) {
            duration = mappedDuration;
        }
    }
    if(!isFinite(duration) || duration <= 0) duration = 1;

    var pct = Math.max(0, Math.min(100, (beat / duration) * 100));
    var progressFill = document.getElementById("progressPlayed");
    if(progressFill) {
        progressFill.style.display = "block";
        progressFill.style.width = pct + "%";
    }

    var tempo = Number(transport.tempo) || 120;
    var sec = beat * 60 / tempo;
    var curElem = document.getElementById("cur");
    if(curElem) curElem.innerHTML = fmt(sec);

    // Use the same expanded playback map as Track Bar.
    if(!map || !map.length){
        var bpb = Number(transport.beatsPerBar) || 4;
        var b = Math.floor(beat / bpb) + 1;
        var bt = Math.floor(beat % bpb) + 1;
        setBarBeatUI(b, bt, b - 1);
        return;
    }

    for(var i = map.length - 1; i >= 0; i--){
        var barInfo = map[i];
        if(beat >= barInfo.startBeat){
            var beatInBar = Math.floor(beat - barInfo.startBeat) + 1;
            setBarBeatUI(barInfo.bar, beatInBar, i);
            return;
        }
    }

    // Before the first mapped measure (e.g. immediately after loading).
    if(map.length) setBarBeatUI(map[0].bar, 1, 0);
}

function setBarBeatUI(bar, beat, occurrenceIndex){
    var bb = document.getElementById("barBeatUI");
    if(bb) bb.innerHTML = bar + " : " + beat;

    // Timeline blocks are indexed by playback occurrence, not printed measure number.
    var activeIndex = Number(occurrenceIndex);
    if(!isFinite(activeIndex)) activeIndex = Math.max(0, Number(bar) - 1);

    var activeBars = document.getElementsByClassName("barActive");
    for(var j = activeBars.length - 1; j >= 0; j--){
        activeBars[j].classList.remove("barActive");
    }

    var activeBlocks = document.getElementsByClassName("bar_" + (activeIndex + 1));
    for(var k = 0; k < activeBlocks.length; k++){
        activeBlocks[k].classList.add("barActive");
    }

    // Follow the current playback block without scrolling on every monitor tick.
    // The marker changes only when playback enters another expanded bar occurrence.
    if(window.__scorikaTrackBarVisibleIndex !== activeIndex && activeBlocks.length){
        var timelineViewport = document.querySelector(".track-timeline-column");
        var activeBlock = activeBlocks[0];
        if(timelineViewport && timelineViewport.clientWidth > 0){
            var viewportRect = timelineViewport.getBoundingClientRect();
            var blockRect = activeBlock.getBoundingClientRect();
            var edgePadding = 18;

            if(blockRect.left < viewportRect.left + edgePadding){
                timelineViewport.scrollLeft -=
                    (viewportRect.left + edgePadding - blockRect.left);
            } else if(blockRect.right > viewportRect.right - edgePadding){
                timelineViewport.scrollLeft +=
                    (blockRect.right - viewportRect.right + edgePadding);
            }
            window.__scorikaTrackBarVisibleIndex = activeIndex;
        }
    }
}

function buildBarMarkers(){
    var container=document.getElementById("barMarkers"); if(!container) return; container.innerHTML="";
    if(!showBars){
        HMAPI.info("Bar Markers Off"); return;
    }else{
        var duration=HMAPI.Transport.songDuration||0, map=HMAPI.Transport.barMap; if(!map||!map.length) return;
        for(var i=0;i<map.length;i++){
            var barBeat=map[i].startBeat, pct=(barBeat/duration)*100;
            var line=document.createElement("div"); line.style.position="absolute"; line.style.left=pct+"%"; line.style.top="0"; line.style.height="100%"; line.style.width="1px"; line.style.background="red";
            var label=document.createElement("div"); label.innerHTML=i+1; label.style.position="absolute"; label.style.left="50%"; label.style.top="-14px"; label.style.transform="translateX(-50%)"; label.style.fontSize="10px"; label.style.color="#900";
            line.appendChild(label); container.appendChild(line);
        }
        HMAPI.info("Bar Markers On");
    }
}

function updateLoopProgress(){
    var loopDiv = document.getElementById("loopProgressPlayed");
    if(!loopDiv) return;

    var Transport = HMAPI.Transport;

    // اگر لوپ فعال نیست، لایه رو صفر کن
    if(!Transport.loop.enabled){
        loopDiv.style.width = "0%";
        return;
    }

    var beat = Transport.getBeat();
    var start = Transport.loop.startBeat;
    var end   = Transport.loop.endBeat;

    // محاسبه درصد طی شده در محدوده لوپ
    var pct = ((beat - start) / (end - start)) * 100;

    // جلوگیری از منفی شدن یا بیشتر از 100٪
    pct = Math.max(0, Math.min(100, pct));

    loopDiv.style.width = pct + "%";
}

// One shared monitor for score controls; renderControls may run for every song.

function updateScoreLoopOverlay() {
    var loopProgress = document.getElementById("loopProgress");
    if (!loopProgress) return;

    var T = HMAPI.Transport;
    if (!T.loop.enabled) {
        loopProgress.style.width = "0%";
        loopProgress.style.left = "0%";
        return;
    }

    var duration = T.songDuration || 1;
    var map = T.barMap;
    if (!map || !map.length) return;

    var loopStartBeat = map[T.loop.startBar]
        ? map[T.loop.startBar].startBeat
        : 0;
    var loopEndBeat = map[T.loop.endBar]
        ? map[T.loop.endBar].startBeat
        : duration;

    var beat = T.getBeat();
    if (beat < loopStartBeat || beat > loopEndBeat) {
        loopProgress.style.width = "0%";
        loopProgress.style.left = (loopStartBeat / duration * 100) + "%";
        return;
    }

    var loopStartPct = (loopStartBeat / duration) * 100;
    var loopLengthPct = ((loopEndBeat - loopStartBeat) / duration) * 100;
    var loopPos = (beat - loopStartBeat) / (loopEndBeat - loopStartBeat);

    loopProgress.style.left = loopStartPct + "%";
    loopProgress.style.width = (loopLengthPct * loopPos) + "%";
}

// Keep the monitor handle on window so every script/load path shares one timer.
function startControlsMonitor() {
    if (window.__scorikaControlsMonitorInterval) {
        clearInterval(window.__scorikaControlsMonitorInterval);
    }

    window.__scorikaControlsMonitorInterval = setInterval(function() {
        if (!window.HMAPI || !HMAPI.Transport) return;

        try {
            var playBtn = document.getElementById("playBtn");
            var isPlaying = HMAPI.Transport.state === "play";
            window.ScorikaSetPlaybackButtonIcon(playBtn, isPlaying);
            var mobilePlayBtn = document.querySelector(".song-mobile-play");
            window.ScorikaSetPlaybackButtonIcon(mobilePlayBtn, isPlaying);

            if (typeof updateProgress === "function") updateProgress();
            if (typeof updateLoopProgress === "function") updateLoopProgress();
            if (typeof updateScoreLoopOverlay === "function") updateScoreLoopOverlay();
        } catch (monitorError) {
            // Avoid flooding the console when one persistent monitor error repeats.
            var monitorErrorKey = monitorError && (monitorError.stack || monitorError.message)
                ? String(monitorError.stack || monitorError.message)
                : String(monitorError);
            if (window.__scorikaControlsMonitorLastError !== monitorErrorKey) {
                window.__scorikaControlsMonitorLastError = monitorErrorKey;
                console.error("Scorika controls monitor:", monitorError);
            }
        }
    }, 50);
}


// Logging helpers are initialized with HMAPI near the start of the application.
// ========================


    // Unlock Audio on first click/touch/keydown
// ========================
(function(){ var unlocked=false; function unlock(){ if(unlocked) return; unlocked=true; HMAPI.resumeAudio(); document.removeEventListener('click',unlock); document.removeEventListener('touchstart',unlock); document.removeEventListener('keydown',unlock); } document.addEventListener('click',unlock); document.addEventListener('touchstart',unlock); document.addEventListener('keydown',unlock); })();
</script>
<script>
// ===============================
// Track Bar Renderer (DEBUG VIEW)
// ===============================
function renderTrackBar(){

    // =============================
    // renderTrackBar(song)
    // =============================

        var song = HMAPI.currentSong;
        var container = document.querySelector(".track-bar");
        if(!container || !song) return;
        
        // پاک‌سازی قبلی (برای reload)
        container.innerHTML = "";
        window.__scorikaTrackBarVisibleIndex = null;
        
        var tinfo = document.createElement("div");
        tinfo.className = "track-info-column";
        container.appendChild(tinfo);
        
        var tline = document.createElement("div");
        tline.className = "track-timeline-column";
        container.appendChild(tline); 

        var tracks = song.tracks || [];
        var barMap = song.flatBarMap || [];

        // =============================
        // Loop Tracks
        // =============================
        for(var i=0; i<tracks.length; i++){

            var track = tracks[i];
            if(!track) continue;

            // =============================
            // Track Info (Left)
            // =============================
            var info = document.createElement("div");
            info.id = "track-" + (i+1);
            info.className = "track-info";

            var num = document.createElement("div");
            num.className = "track-num";
            num.innerHTML = (i+1);

            var name = document.createElement("div");
            name.className = "track-name";
            name.textContent = track.name || ("Track " + (i+1));
            
            // =============================
            // Track Active Styling
            // =============================
            if(HMAPI.activeTrackId && HMAPI.activeTrackId === i+1){
                name.style.color = "red";
                name.style.fontWeight = "bold";
            } else {
                // حالت غیر اکتیو
                name.style.color = "";
                name.style.fontWeight = "";
            }

            var btns = document.createElement("div");
            btns.className = "track-btns";

            var solo = document.createElement("button");
            solo.className = "btn solo";
            solo.innerHTML = "S";

            var mute = document.createElement("button");
            mute.className = "btn mute";
            mute.innerHTML = "M";

            btns.appendChild(solo);
            btns.appendChild(mute);

            var inst = document.createElement("div");
            inst.className = "track-inst";
            var Ginst = getInstrumentByProgram(track.instrument && track.instrument.midiProgram);
            var activeInst = getInstrumentByProgram(HMAPI.midiProgram);
            inst.textContent = (Ginst && Ginst.name) || (activeInst && activeInst.name) || "Unknown Instrument";
            inst.addEventListener("click", function () {
                var btn = document.getElementById("InstrumentBtn");
                if (btn) btn.click();
            });

            info.appendChild(num);
            info.appendChild(name);
            info.appendChild(btns);
            info.appendChild(inst);

            // =============================
            // Timeline
            // =============================
        
            // =============================
            // Track Row
            // =============================

            var row = document.createElement("div");
            row.className = "track-timeline-row";
            var timeline = document.createElement("div");
            timeline.className = "track-timeline";

            var beatsWrap = document.createElement("div");
            beatsWrap.className = "beats";

            for(var b=0; b<barMap.length; b++){
                var barInfo = barMap[b];
                var Bar = document.createElement("div");
                Bar.className = "bar bar_row_"+(1+i)+" bar_"+(b+1);
                Bar.setAttribute("data-bar-index", b);
                Bar.setAttribute("data-measure-index", barInfo.measureIndex);
                Bar.title = "Measure " + barInfo.bar +
                    (barInfo.occurrenceIndex > 0 ? " · Playback " + (barInfo.occurrenceIndex + 1) : "");
                Bar.setAttribute("aria-label", Bar.title);

                // Show source measure numbers (not playback occurrence numbers).
                var measureNumber = parseInt(barInfo.bar, 10);
                if(isFinite(measureNumber) && measureNumber > 1 && measureNumber % 5 === 0){
                    var measureLabel = document.createElement("span");
                    measureLabel.className = "bar-measure-number";
                    measureLabel.textContent = String(measureNumber);
                    measureLabel.style.display =
                        window.__scorikaTrackBarMeasureNumbersEnabled === false ? "none" : "block";
                    Bar.appendChild(measureLabel);
                }

                (function(bar, barIndex){
                    bar.addEventListener("click", function(e){
                        e.preventDefault();
                        if(HMAPI.playFromBar) HMAPI.playFromBar(barIndex);
                    });
                })(Bar, b);

                beatsWrap.appendChild(Bar);
            }

            timeline.appendChild(beatsWrap);
            
            var loopBtn = document.getElementById("loopBtn");
    
            // =============================
            // Assemble
            // =============================
            tinfo.appendChild(info);
            row.appendChild(timeline);
            tline.appendChild(row);

        }
        TrackBarBTN(); // وصل کردن دکمه‌های Solo / Mute / Track Select
    };

    // Measure labels are enabled by default and can be controlled from the console.
    if(typeof window.__scorikaTrackBarMeasureNumbersEnabled === "undefined"){
        window.__scorikaTrackBarMeasureNumbersEnabled = true;
    }

    HMAPI.setTrackBarMeasureNumbersEnabled = function(enabled){
        var show = enabled !== false;
        window.__scorikaTrackBarMeasureNumbersEnabled = show;
        var labels = document.getElementsByClassName("bar-measure-number");
        for(var i=0; i<labels.length; i++){
            labels[i].style.display = show ? "block" : "none";
        }
        return show;
    };

    HMAPI.getTrackBarMeasureNumbersEnabled = function(){
        return window.__scorikaTrackBarMeasureNumbersEnabled !== false;
    };

    var TrackUIState = {
        solo: {},   // {0:true, 2:true}
        mute: {}    
    };

    // Track IDs are reused for each newly loaded song, so UI rules must not leak.
    HMAPI.resetTrackUIState = function(){
        TrackUIState.solo = {};
        TrackUIState.mute = {};
    };
    
    function applyTrackStateToHMAPI(){

        var hasSolo = Object.keys(TrackUIState.solo).length > 0;
        var now = HMAPI.getAudioCtx().currentTime;
    
        for(var id in HMAPI.Tracks){
            if(!HMAPI.Tracks.hasOwnProperty(id)) continue;
    
            var trackId = parseInt(id);
            var t = HMAPI.Tracks[trackId];

            if(!t || !t.gainNode || !t.gainNode.gain){
                console.log("⏸ APPLY skipped (no gain yet) track", trackId);
                continue;
            }
    
            var audible = true;
    
            if(TrackUIState.mute[trackId]){
                audible = false;
            }else if(hasSolo && !TrackUIState.solo[trackId]){
                audible = false;
            }
    
            var target = audible ? 1 : 0;
    
            t.gainNode.gain.setTargetAtTime(target, now, 0.01);
    
            console.log(
                "🎚 APPLY track", trackId,
                "gain =", target,
                "solo =", !!TrackUIState.solo[trackId],
                "mute =", !!TrackUIState.mute[trackId]
            );
        }
    }
    

    function updateTrackButtonsUI(){
    
        var tracks = document.getElementsByClassName("track-info");
        var total = tracks.length;
    
        var soloIndexes = Object.keys(TrackUIState.solo);
        var muteIndexes = Object.keys(TrackUIState.mute);
    
        // 🔁 Global Reset هوشمند
        if(soloIndexes.length === total && muteIndexes.length === 0){
            TrackUIState.solo = {};
            TrackUIState.mute = {};
            soloIndexes = [];
            muteIndexes = [];
        }

        var hasAnyRule = soloIndexes.length > 0 || muteIndexes.length > 0;
    
        for(var i = 0; i < total; i++){
    
            var trackId = i + 1;
            var soloBtn = tracks[i].getElementsByClassName("solo")[0];
            var muteBtn = tracks[i].getElementsByClassName("mute")[0];
    
            // اول همه پاک
            soloBtn.classList.remove("solo-on");
            muteBtn.classList.remove("mute-on");
    
            if(!hasAnyRule) continue;
    
            // 1️⃣ Mute صریح (اولویت بالاتر)
            if(TrackUIState.mute[trackId]){
                muteBtn.classList.add("mute-on");
                continue;
            }
    
            // 2️⃣ Solo صریح
            if(TrackUIState.solo[trackId]){
                soloBtn.classList.add("solo-on");
                continue;
            }
    
            // 3️⃣ اتوماتیک‌ها
            if(soloIndexes.length > 0){
                muteBtn.classList.add("mute-on");
            }
            else if(muteIndexes.length > 0){
                soloBtn.classList.add("solo-on");
            }
        }
    
        applyTrackStateToHMAPI();
    }
    
    // =============================
    // Highlight Active Track
    // =============================
    function updateActiveTrackUI(activeTrackId){
        var tracks = document.getElementsByClassName("track-info");
        for(var i=0; i<tracks.length; i++){
            var info = tracks[i];
            var name = info.getElementsByClassName("track-name")[0];
            var trackId = i + 1;
    
            if(trackId === activeTrackId){
                // -------------------------
                // ترک فعال → فونت بولد و قرمز
                // -------------------------
                name.style.color = "red";
                name.style.fontWeight = "bold";
            } else {
                // -------------------------
                // ترک غیر فعال → برگشت به حالت عادی
                // -------------------------
                name.style.color = "";
                name.style.fontWeight = "";
            }
        }
    }
    
    // =============================
    // Update Track Instrument Name
    // =============================
    function updateTrackInstrumentUI(newInstrument){
        var tracks = document.getElementsByClassName("track-info");
        var trackId = HMAPI.activeTrackId;
        if(trackId < 1 || trackId > tracks.length) return;
    
        var info = tracks[trackId - 1];
        var instDiv = info.getElementsByClassName("track-inst")[0];
        if(!instDiv) return;

        // گرفتن نام ساز جدید
        var Ginst = getInstrumentByProgram(newInstrument);
        instDiv.textContent = (Ginst && Ginst.name) || "Unknown Instrument";
    
    }

    function onSoloClick(trackId){
     
        if(TrackUIState.mute[trackId]){
            delete TrackUIState.mute[trackId];
            TrackUIState.solo[trackId] = true;
        }
        else if(TrackUIState.solo[trackId]){
            delete TrackUIState.solo[trackId];
        }
        else{
            TrackUIState.solo[trackId] = true;
        }

        updateTrackButtonsUI();
    }
     
    function onMuteClick(trackId){
    
        if(TrackUIState.mute[trackId]){
            delete TrackUIState.mute[trackId];
        }
        else{
            TrackUIState.mute[trackId] = true;
        }

        updateTrackButtonsUI();
    }
    
    function TrackBarBTN(){
    
        var tr = document.getElementsByClassName("track-info");
    
        for(var i = 0; i < tr.length; i++){
    
            var info = tr[i];
            var solo = tr[i].getElementsByClassName("solo")[0];
            var mute = tr[i].getElementsByClassName("mute")[0];
            var trackId = i + 1;
    
            info.onclick = (function(id){
                return function(){
                    HMAPI.setActiveTrack(id);
                };
            })(trackId);
            
            solo.onclick = (function(id){
                return function(){
                    onSoloClick(id);
                };
            })(trackId);
    
            mute.onclick = (function(id){
                return function(){
                    onMuteClick(id);
                };
            })(trackId);
        }
    }
    
    var BASE_OCTAVE = 4;
    var BASE_C_KEY  = 60;

    var NOTE_ORDER = ['C','Db','D','Eb','E','F','Gb','G','Ab','A','Bb','B'];
    
    function updatePianoOctave(octave){
        var delta = octave - BASE_OCTAVE;
        var keys = document.querySelectorAll('#CPiano .keys');
    
        for(var i = 0; i < keys.length; i++){
            var el = keys[i];
    
            var oldKey  = parseInt(el.getAttribute('data-key'), 10);
            var newKey  = oldKey + (delta * 12);
    
            var noteIndex = (newKey - BASE_C_KEY) % 12;
            if(noteIndex < 0) noteIndex += 12;
    
            var noteName = NOTE_ORDER[noteIndex] + octave;
    
            el.setAttribute('data-key', newKey);
            el.setAttribute('data-note', noteName);
    
        }
    }
    
    var OctSlider = document.getElementById('OctSlider');
    var OctNum  = document.getElementById('OctNum');
    
    if (OctSlider) {
        OctSlider.addEventListener('input', function(){
            var octave = parseInt(this.value, 10);
            if (OctNum) OctNum.textContent = "OCT "+octave;
            updatePianoOctave(octave);
        });
    }
    
    
    
    
</script>
</body>
</html>