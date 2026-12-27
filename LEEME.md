# Celular – Fabric 1.21.1 (Fase 1)

Necesita Fabric Loader 0.16+, Fabric API y Java 21. Funciona en mundo propio, LAN y servidor
(el mod va en el servidor y en todos los clientes).

## Compilar con GitHub
1. Repositorio nuevo en GitHub (ejemplo: celular-fabric).
2. Sube el CONTENIDO de esta carpeta (build.gradle, settings.gradle, gradle.properties, src, .github).
   Si .github no se sube, crea `.github/workflows/build.yml` a mano y pega su contenido.
3. Acciones -> espera el check verde -> Artifacts -> celular-jar.
4. Pon el .jar en mods, junto a Fabric API.

## Uso
- Receta: 8 lingotes de hierro (marco), un panel de vidrio al centro y redstone abajo al centro.
- Click derecho con el celular en la mano, o tecla P si lo llevas en el inventario.
- Contactos: botón + -> @usuario del mundo y nombre -> Guardar. Rueda del ratón para desplazarte.
- Los contactos se guardan en config/celular_contacts.json de cada jugador.

## Hecho en la fase 1
Pantalla de inicio, iconos, dock, Contactos.
## Siguientes fases
2) Llamadas con voz (Simple Voice Chat)  3) Cámara y galería  4) Música por enlaces y parlante  5) Ajustes
