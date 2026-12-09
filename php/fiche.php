<?php

declare(strict_types=1);

$apiBaseUrl = 'http://localhost:8080/Patient';
$error = null;
$patient = null;

$id = isset($_GET['id']) ? trim((string) $_GET['id']) : '';

if ($id === '' || !ctype_digit($id) || (int) $id <= 0) {
    $error = 'Identifiant de patient invalide.';
    http_response_code(400);
} else {
    $context = stream_context_create([
        'http' => [
            'method' => 'GET',
            'timeout' => 5,
            'ignore_errors' => true,
            'header' => "Accept: application/json\r\n",
        ],
    ]);

    $raw = @file_get_contents($apiBaseUrl . '/api/patient?id=' . urlencode($id), false, $context);

    if ($raw === false) {
        $error = "Impossible de contacter l'API patient.";
        http_response_code(502);
    } else {
        $patient = json_decode($raw, true);

        if (!is_array($patient)) {
            $error = "Reponse invalide de l'API patient.";
            http_response_code(502);
        } elseif (isset($patient['error'])) {
            $error = (string) $patient['error'];
            $patient = null;
            http_response_code(404);
        }
    }
}

function e($value): string
{
    return htmlspecialchars((string) ($value ?? ''), ENT_QUOTES, 'UTF-8');
}
?>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Fiche patient</title>
</head>
<body>
    <h1>Fiche du patient</h1>

    <?php if ($error !== null): ?>
        <p style="color:#b00020;"><?= e($error) ?></p>
    <?php else: ?>
        <table border="1" cellpadding="8" cellspacing="0">
            <tr><th align="left">Nom</th><td><?= e($patient['nom'] ?? '') ?></td></tr>
            <tr><th align="left">Prenom</th><td><?= e($patient['prenom'] ?? '') ?></td></tr>
            <tr><th align="left">Sexe</th><td><?= e($patient['sexe'] ?? '') ?></td></tr>
            <tr><th align="left">Date de naissance</th><td><?= e($patient['dateNaissance'] ?? '') ?></td></tr>
            <tr><th align="left">Telephone</th><td><?= e($patient['telephone'] ?? '') ?></td></tr>
            <tr><th align="left">Email</th><td><?= e($patient['email'] ?? '') ?></td></tr>
            <tr><th align="left">Adresse</th><td><?= e($patient['adresse'] ?? '') ?></td></tr>
        </table>

        <h2>QR code</h2>
        <img src="<?= e($apiBaseUrl) ?>/patient/qr?id=<?= (int) ($patient['id'] ?? 0) ?>"
             alt="QR code du patient" width="200" height="200">
    <?php endif; ?>

    <p><a href="<?= e($apiBaseUrl) ?>/">Retour a la liste</a></p>
</body>
</html>
