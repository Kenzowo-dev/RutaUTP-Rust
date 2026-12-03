package com.example.rutautpnative

import com.example.rutautpnative.data.gtfs.GTFSNombreParser
import kotlinx.serialization.json.*
import org.junit.Assert.*
import org.junit.Test
import java.io.File

// El backend compartido rechaza con LINE_MISMATCH toda observación cuya `linea`
// no coincida con la que él deriva del feed (`parse_short_name`). Si el parser de
// Android se separara, los micros de esa línea nunca aparecerían en el mapa y no
// habría ningún error visible. `backend/tests/linea-contract.json` fija el
// resultado del backend; esta prueba exige el mismo al parser Kotlin
// (equivalente Android de `backend/tools/parity_linea.sh`).
class LineaContratoServidorTest {
    private val contrato get() = Json.parseToJsonElement(
        File(requireNotNull(System.getProperty("rutautp.backendTests")), "linea-contract.json").readText()
    ).jsonObject.getValue("routes").jsonArray.map { it.jsonObject }

    @Test fun cadaRutaDerivaLaMismaLineaYVarianteQueElBackend() {
        assertTrue(contrato.isNotEmpty())
        for (ruta in contrato) {
            val shortName = ruta.getValue("shortName").jsonPrimitive.content
            val r = GTFSNombreParser.lineaYVariante(shortName)
            val id = ruta.getValue("routeId").jsonPrimitive.content
            assertEquals(id, ruta.getValue("linea").jsonPrimitive.content, r.linea)
            assertEquals(id, ruta.getValue("variante").jsonPrimitive.content, r.variante)
        }
    }

    @Test fun elFeedEmpaquetadoTieneLasMismasRutasQueElDelServidor() {
        val routes = File(requireNotNull(System.getProperty("rutautp.assets")), "gtfs/routes.txt")
        val lineas = routes.readLines(Charsets.UTF_8).map { it.removePrefix("﻿") }.filter { it.isNotBlank() }
        val encabezado = lineas.first().split(",")
        val id = encabezado.indexOf("route_id")
        val nombre = encabezado.indexOf("route_short_name")
        assertTrue(id >= 0 && nombre >= 0)
        // Basta un CSV simple: los nombres cortos del feed no contienen comas.
        val empaquetadas = lineas.drop(1).associate { fila ->
            val campos = fila.split(",")
            campos[id] to campos[nombre].removeSurrounding("\"").replace("\"\"", "\"")
        }
        val servidor = contrato.associate {
            it.getValue("routeId").jsonPrimitive.content to it.getValue("shortName").jsonPrimitive.content
        }
        assertEquals(servidor, empaquetadas)
    }
}
