package com.tua.baul

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Aparece en «Compartir» como «Favoritos en Baúl».
 * Desde otra galería: seleccionas fotos → Compartir → Favoritos en Baúl.
 * No copia nada: solo marca esas fotos como favoritas en Baúl.
 */
class FavoritosActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val uris = recibidos(intent)
        if (uris.isEmpty()) {
            Toast.makeText(this, "No llegó ninguna foto", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        lifecycleScope.launch {
            val n = withContext(Dispatchers.IO) { Favoritos.marcarCompartidos(this@FavoritosActivity, uris) }
            val texto = when {
                n == 0 -> "No reconocí esas fotos. ¿Están en el almacenamiento del teléfono?"
                n == uris.size -> if (n == 1) "1 favorito agregado a Baúl" else "$n favoritos agregados a Baúl"
                else -> "$n de ${uris.size} marcados como favoritos en Baúl"
            }
            Toast.makeText(this@FavoritosActivity, texto, Toast.LENGTH_LONG).show()
            finish()
        }
    }

    @Suppress("DEPRECATION")
    private fun recibidos(i: Intent): List<Uri> {
        val lista = mutableListOf<Uri>()
        when (i.action) {
            Intent.ACTION_SEND -> i.getParcelableExtra<Uri>(Intent.EXTRA_STREAM)?.let { lista += it }
            Intent.ACTION_SEND_MULTIPLE -> i.getParcelableArrayListExtra<Uri>(Intent.EXTRA_STREAM)?.let { lista += it }
        }
        i.clipData?.let { cd -> for (k in 0 until cd.itemCount) cd.getItemAt(k).uri?.let { lista += it } }
        return lista.distinct()
    }
}
