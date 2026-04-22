Sigue estos pasos en orden para limpiar el desastre y subir tu comentario:

1. Sincroniza tu rama (El "Pull" correcto)
Como el servidor tiene cambios de tu compañero, Git no te deja hacer push hasta que tú no tengas esos cambios. Ejecuta esto en la terminal:

PowerShell
git pull origin feature/Endpoint-POST-/auth/register
Escenarios posibles al hacer esto:

Si se abre un editor de texto (Vim): Es para que escribas un mensaje de "Merge". Solo escribe :wq y dale a Enter para salir y guardar.

Si hay conflictos: Verás archivos en rojo. Tendrás que elegir si te quedas con tu código, el de tu compañero o ambos. Una vez corregidos, haces git add . y git commit.

2. Sube tus cambios
Una vez que el pull haya terminado con éxito (es decir, que tu código local ya incluya lo de tu compañero), ya puedes hacer el envío:

PowerShell
git push origin feature/Endpoint-POST-/auth/register
¿Por qué te salió el error [rejected] (non-fast-forward)?
Este error ocurre porque intentaste "empujar" tus cambios a la fuerza sin tener lo que hizo tu compañero. Git protege el repositorio para que no borres accidentalmente el trabajo de los demás.

Consejo para el futuro:
Antes de empezar a trabajar cada día, acostúmbrate a hacer un git pull. Así siempre trabajarás sobre la última versión.