<?php
/*
 * JWT authentication helpers.
 * Production secret is supplied by the host as SCORIKA_JWT_SECRET.
 * Never commit signing keys to the repository.
 */
$scorikaJwtSecret = getenv('SCORIKA_JWT_SECRET');
if (!is_string($scorikaJwtSecret)) $scorikaJwtSecret = '';
if (!defined('JWT_SECRET')) define('JWT_SECRET', $scorikaJwtSecret);

function IsJWTSecretConfigured() {
    return defined('JWT_SECRET') && strlen((string)JWT_SECRET) >= 64;
}

function base64UrlEncode($data) {
    return rtrim(strtr(base64_encode($data), '+/', '-_'), '=');
}

function base64UrlDecode($data) {
    $pad = strlen($data) % 4;
    if ($pad > 0) $data .= str_repeat('=', 4 - $pad);
    return base64_decode(strtr($data, '-_', '+/'));
}

function GenerateJWT($payload) {
    if (!IsJWTSecretConfigured()) return null;
    $header = ['alg' => 'HS256', 'typ' => 'JWT'];
    $headerEncoded = base64UrlEncode(json_encode($header));
    $payloadEncoded = base64UrlEncode(json_encode($payload));
    $signature = hash_hmac('sha256', $headerEncoded . '.' . $payloadEncoded, JWT_SECRET, true);
    return $headerEncoded . '.' . $payloadEncoded . '.' . base64UrlEncode($signature);
}

function VerifyJWT($token) {
    if (!IsJWTSecretConfigured()) return null;
    $parts = explode('.', (string)$token);
    if (count($parts) !== 3) return null;
    list($headerEncoded, $payloadEncoded, $signatureEncoded) = $parts;
    $header = json_decode(base64UrlDecode($headerEncoded), true);
    if (!is_array($header) || ($header['alg'] ?? '') !== 'HS256') return null;
    $expectedSig = base64UrlEncode(hash_hmac('sha256', $headerEncoded . '.' . $payloadEncoded, JWT_SECRET, true));
    if (!hash_equals($expectedSig, $signatureEncoded)) return null;
    $payload = json_decode(base64UrlDecode($payloadEncoded), true);
    if (!is_array($payload) || !isset($payload['exp']) || (int)$payload['exp'] < time()) return null;
    return $payload;
}

function GetUserIdFromAccessToken() {
    $headers = function_exists('getallheaders') ? getallheaders() : [];
    $authHeader = $headers['Authorization'] ?? $headers['authorization'] ?? ($_SERVER['HTTP_AUTHORIZATION'] ?? '');
    if (strpos((string)$authHeader, 'Bearer ') !== 0) return null;
    $payload = VerifyJWT(substr((string)$authHeader, 7));
    if (!$payload || !isset($payload['sub'])) return null;
    return (int)$payload['sub'];
}
?>