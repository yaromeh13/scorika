<?php

    define('JWT_SECRET', 'a3f9c8e21b4d6f7a9c0e3b5d8f1a2c4e6b9d0f3a5c7e9b1d4f6a8c0e2b4d6f8a');
    
    function base64UrlEncode($data) {
        return rtrim(strtr(base64_encode($data), '+/', '-_'), '=');
    }
    
    function base64UrlDecode($data) {
        $pad = strlen($data) % 4;
        if ($pad > 0) {
            $data .= str_repeat('=', 4 - $pad);
        }
        return base64_decode(strtr($data, '-_', '+/'));
    }
    
    function GenerateJWT($payload) {
        $header = ['alg' => 'HS256', 'typ' => 'JWT'];
        $headerEncoded = base64UrlEncode(json_encode($header));
        $payloadEncoded = base64UrlEncode(json_encode($payload));
        $signature = hash_hmac('sha256', $headerEncoded . '.' . $payloadEncoded, JWT_SECRET, true);
        $signatureEncoded = base64UrlEncode($signature);
        return $headerEncoded . '.' . $payloadEncoded . '.' . $signatureEncoded;
    }
    
    function VerifyJWT($token) {
        $parts = explode('.', $token);
        if (count($parts) !== 3) { return null; }
        list($headerEncoded, $payloadEncoded, $signatureEncoded) = $parts;
        $expectedSig = base64UrlEncode(hash_hmac('sha256', $headerEncoded . '.' . $payloadEncoded, JWT_SECRET, true));
        if (!hash_equals($expectedSig, $signatureEncoded)) { return null; }
        $payload = json_decode(base64UrlDecode($payloadEncoded), true);
        if (!$payload || !isset($payload['exp']) || $payload['exp'] < time()) { return null; }
        return $payload;
    }
    
    function GetUserIdFromAccessToken() {
        $headers = getallheaders();
        $authHeader = isset($headers['Authorization']) ? $headers['Authorization'] : '';
        if (strpos($authHeader, 'Bearer ') !== 0) { return null; }
        $token = substr($authHeader, 7);
        $payload = VerifyJWT($token);
        if (!$payload || !isset($payload['sub'])) { return null; }
        return (int)$payload['sub'];
    }
?>