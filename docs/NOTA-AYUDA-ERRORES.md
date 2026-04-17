El comando de Limpieza (Paleta de Comandos)
Este NO se escribe en la terminal negra de abajo.

Presiona en tu teclado al mismo tiempo: Ctrl + Shift + P.

Se abrirá una barrita de búsqueda arriba en el centro de VS Code.

Escribe ahí: Java: Clean Java Language Server Workspace.

Selecciónalo con el ratón o con Enter.

Te saldrá un aviso abajo a la derecha preguntando si quieres reiniciar y borrar la caché, dile que "Restart and delete".



El comando de Maven (Terminal)
El comando que sí va en la terminal de abajo (donde estabas escribiendo) es el del Wrapper. Como no tienes Maven instalado en Windows (por eso te daba error el comando mvn), usa el archivo que viene dentro de tu proyecto:

Escribe esto en la terminal:

PowerShell
./mvnw clean install -U
(Fíjate en el punto y la barra ./ al principio, son fundamentales en PowerShell).