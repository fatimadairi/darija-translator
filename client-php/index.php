<?php
$apiUrl  = getenv('API_URL') ?: 'http://localhost:8080/api/translate';
$apiUser = getenv('API_USER') ?: 'admin';
$apiPass = getenv('API_PASSWORD') ?: '';

$text = '';
$translation = '';
$error = '';

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    $text = trim($_POST['text'] ?? '');

    if ($apiPass === '') {
        $error = "Définissez la variable d'environnement API_PASSWORD avant de lancer le serveur PHP.";
    } elseif ($text === '') {
        $error = 'Entrez un texte à traduire.';
    } else {
        $ch = curl_init($apiUrl);
        curl_setopt_array($ch, [
            CURLOPT_POST           => true,
            CURLOPT_RETURNTRANSFER => true,
            CURLOPT_TIMEOUT        => 90,
            CURLOPT_HTTPHEADER     => ['Content-Type: application/json'],
            CURLOPT_USERPWD        => $apiUser . ':' . $apiPass,
            CURLOPT_POSTFIELDS     => json_encode(['text' => $text], JSON_UNESCAPED_UNICODE),
        ]);

        $body    = curl_exec($ch);
        $status  = curl_getinfo($ch, CURLINFO_HTTP_CODE);
        $curlErr = curl_error($ch);
        curl_close($ch);

        if ($body === false) {
            $error = 'Impossible de joindre le serveur. Est-il lancé ? (' . $curlErr . ')';
        } elseif ($status === 401) {
            $error = 'Erreur 401 : identifiants incorrects.';
        } elseif ($status === 400) {
            $error = 'Erreur 400 : texte vide ou invalide.';
        } elseif ($status !== 200) {
            $error = 'Erreur du serveur (' . $status . ').';
        } else {
            $data = json_decode($body, true);
            $translation = $data['translation'] ?? '';
        }
    }
}
?>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Darija Translator - Client PHP</title>
    <style>
        body { font-family: sans-serif; max-width: 600px; margin: 30px auto; }
        textarea { width: 100%; height: 100px; box-sizing: border-box; }
        button { margin-top: 8px; padding: 8px 16px; cursor: pointer; }
        .result { margin-top: 16px; padding: 12px; border: 1px solid #ccc;
            border-radius: 6px; font-size: 20px; direction: rtl; text-align: right; }
        .error { margin-top: 16px; color: #b00020; }
    </style>
</head>
<body>
<h1>Traduction en Darija</h1>
<form method="post">
    <textarea name="text" placeholder="Texte à traduire"><?= htmlspecialchars($text) ?></textarea>
    <button type="submit">Traduire</button>
</form>

<?php if ($error): ?>
    <div class="error"><?= htmlspecialchars($error) ?></div>
<?php endif; ?>

<?php if ($translation): ?>
    <div class="result"><?= htmlspecialchars($translation) ?></div>
<?php endif; ?>
</body>
</html>