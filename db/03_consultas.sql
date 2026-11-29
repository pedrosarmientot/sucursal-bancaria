-- =====================================================================
-- Script 3: consultas para los reportes que pide el problema
-- =====================================================================

-- C1. Tiempo promedio de espera y de atención por trámite (últimos 7 días)
--     espera   = hora de llamada - hora de emisión
--     atención = hora de fin     - hora de llamada
SELECT t.nombre AS tramite,
       COUNT(*) FILTER (WHERE u.estado = 'ATENDIDO')       AS atendidos,
       COUNT(*) FILTER (WHERE u.estado = 'NO_SE_PRESENTO') AS no_presentados,
       ROUND(AVG(EXTRACT(EPOCH FROM (u.hora_llamada - u.hora_emision)) / 60), 1) AS espera_promedio_min,
       ROUND(AVG(EXTRACT(EPOCH FROM (u.hora_fin - u.hora_llamada)) / 60), 1)     AS atencion_promedio_min
FROM tramite t
LEFT JOIN turno u ON u.codigo_tramite = t.codigo AND u.fecha >= CURRENT_DATE - 7
GROUP BY t.codigo, t.nombre, t.orden
ORDER BY t.orden;

-- C2. Personas en cada cola y tiempo estimado de espera para quien llegue ahora:
--     (personas por delante × minutos del trámite) / ventanillas abiertas que lo atienden
SELECT t.nombre AS tramite,
       (SELECT COUNT(*) FROM turno u
         WHERE u.codigo_tramite = t.codigo AND u.fecha = CURRENT_DATE
           AND u.estado = 'EN_ESPERA') AS personas_en_cola,
       (SELECT COUNT(*) FROM ventanilla_tramite vt JOIN ventanilla v ON v.numero = vt.numero_ventanilla
         WHERE vt.codigo_tramite = t.codigo AND v.abierta) AS ventanillas_abiertas,
       CEIL((SELECT COUNT(*) FROM turno u
              WHERE u.codigo_tramite = t.codigo AND u.fecha = CURRENT_DATE AND u.estado = 'EN_ESPERA')
            * t.minutos_estimados * 1.0
            / NULLIF((SELECT COUNT(*) FROM ventanilla_tramite vt JOIN ventanilla v ON v.numero = vt.numero_ventanilla
                       WHERE vt.codigo_tramite = t.codigo AND v.abierta), 0)) AS espera_estimada_min
FROM tramite t
ORDER BY t.orden;

-- C3. Contenido de las colas de hoy, en orden de llegada (el primero de cada trámite es el frente)
SELECT t.nombre AS tramite,
       t.prefijo || '-' || LPAD(u.numero::TEXT, 3, '0') AS turno,
       u.hora_emision,
       FLOOR(EXTRACT(EPOCH FROM (LOCALTIME - u.hora_emision)) / 60) AS minutos_esperando
FROM turno u
JOIN tramite t ON t.codigo = u.codigo_tramite
WHERE u.fecha = CURRENT_DATE AND u.estado = 'EN_ESPERA'
ORDER BY t.orden, u.hora_emision;

-- C4. Siguiente cliente que debe llamar la ventanilla 3: el que más tiempo lleva
--     esperando entre los trámites que atiende (con los datos de prueba: P-014)
SELECT t.prefijo || '-' || LPAD(u.numero::TEXT, 3, '0') AS turno_a_llamar,
       FLOOR(EXTRACT(EPOCH FROM (LOCALTIME - u.hora_emision)) / 60) AS minutos_esperando
FROM turno u
JOIN tramite t ON t.codigo = u.codigo_tramite
JOIN ventanilla_tramite vt ON vt.codigo_tramite = u.codigo_tramite AND vt.numero_ventanilla = 3
WHERE u.fecha = CURRENT_DATE AND u.estado = 'EN_ESPERA'
ORDER BY u.hora_emision
LIMIT 1;

-- C5. Pantalla de sala: último turno llamado y ventanilla a la que debe ir el cliente
SELECT t.prefijo || '-' || LPAD(u.numero::TEXT, 3, '0') AS turno,
       u.numero_ventanilla AS ventanilla,
       u.hora_llamada
FROM turno u
JOIN tramite t ON t.codigo = u.codigo_tramite
WHERE u.fecha = CURRENT_DATE AND u.hora_llamada IS NOT NULL
ORDER BY u.hora_llamada DESC
LIMIT 1;

-- C6. Turnos atendidos y no presentados hoy por cada ventanilla y su cajero
SELECT v.numero AS ventanilla,
       c.nombre AS cajero,
       COUNT(u.id) FILTER (WHERE u.estado = 'ATENDIDO')       AS atendidos,
       COUNT(u.id) FILTER (WHERE u.estado = 'NO_SE_PRESENTO') AS no_presentados
FROM ventanilla v
LEFT JOIN cajero c ON c.codigo = v.codigo_cajero
LEFT JOIN turno u ON u.numero_ventanilla = v.numero AND u.fecha = CURRENT_DATE
GROUP BY v.numero, c.nombre
ORDER BY v.numero;
