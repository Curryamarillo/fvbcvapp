package com.example.fbcvapp.ui

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.fbcvapp.R

// escudos: slug del club
private val escudos = mapOf(
    "valencia_basket" to R.drawable.club_valencia_basket,
    "lucentum_alicante" to R.drawable.club_lucentum_alicante,
    "amics_castello" to R.drawable.club_amics_castello,
    "upb_gandia" to R.drawable.club_upb_gandia,
    "cb_benicarlo" to R.drawable.club_cb_benicarlo,
    "cb_lliria" to R.drawable.club_cb_lliria,
    "horta_godella" to R.drawable.club_horta_godella,
    "cb_salou" to R.drawable.club_cb_salou,
    "bisbal_basquet" to R.drawable.club_bisbal_basquet,
    "cb_prat" to R.drawable.club_cb_prat,
)

fun escudoRes(slug: String): Int = escudos[slug] ?: R.drawable.ic_escudo_generico

@Composable
fun Escudo(slug: String, modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(escudoRes(slug)),
        contentDescription = null,
        modifier = modifier,
        contentScale = ContentScale.Fit,
    )
}
