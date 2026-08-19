package com.kendang.realpads

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Nilai default (dipakai tombol reset per baris di dialog ini).
private const val DEFAULT_PAD_VOLUME = 1f
private const val DEFAULT_PAD_TUNE = 0f
private const val DEFAULT_PAD_REVERB = 0f

// Dialog "Pengaturan": per pad (P1..P12) di preset yang lagi aktif, ada 3 slider -
// Volume, Tune (semitone), dan Reverb (send ke bus reverb bersama). Semua berubah
// langsung kedengeran efeknya (callback dipanggil live tiap geser, gak nunggu tombol
// konfirmasi) - konsisten sama slider volume kendang/musik yang udah ada. Tiap baris
// juga punya ikon reset sendiri (Icons.Filled.RestartAlt) buat balikin nilai itu ke
// default dengan sekali tap, gak perlu geser manual slider-nya pelan-pelan.
@Composable
fun PadVolumeDialog(
    preset: Int,
    padVolumes: Map<Int, Float>,
    padTunes: Map<Int, Float>,
    padReverbs: Map<Int, Float>,
    glerEnabled: Boolean,
    onGlerEnabledChange: (Boolean) -> Unit,
    onVolumeChange: (pad: Int, volume: Float) -> Unit,
    onTuneChange: (pad: Int, semitones: Float) -> Unit,
    onReverbChange: (pad: Int, amount: Float) -> Unit,
    onDismiss: () -> Unit
) {
    val scrollState = rememberScrollState()
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PanelColor,
        title = { Text("Pengaturan Pad - P$preset", color = PadTextColor, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .width(280.dp)
                    .heightIn(max = 460.dp)
                    .verticalScroll(scrollState)
                    .padding(end = 10.dp)
            ) {
                // Toggle efek GLER (layar bergetar pas mukul pad nada rendah/kick) -
                // biar user yang gak suka efeknya bisa matiin sesuai selera, tanpa
                // ngilangin deteksi bass otomatis di pad-nya sendiri.
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Efek GLER",
                            color = PadTextColor,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                        Text(
                            "Layar bergetar pas mukul pad bass/kick",
                            color = TextDim,
                            fontSize = 11.sp
                        )
                    }
                    Switch(
                        checked = glerEnabled,
                        onCheckedChange = onGlerEnabledChange,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = ThemeState.accentColor,
                            checkedTrackColor = ThemeState.accentColor.copy(alpha = 0.5f)
                        )
                    )
                }

                Spacer(Modifier.height(12.dp))
                HorizontalDivider(color = PadLineColor)
                Spacer(Modifier.height(12.dp))

                (1..PresetStorage.MAX_PAD).forEach { pad ->
                    val volume = padVolumes[pad] ?: DEFAULT_PAD_VOLUME
                    val tune = padTunes[pad] ?: DEFAULT_PAD_TUNE
                    val reverb = padReverbs[pad] ?: DEFAULT_PAD_REVERB

                    Text(
                        "PAD $pad",
                        color = TextDim,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 6.dp, bottom = 2.dp)
                    )

                    PadParamRow(
                        label = "Vol",
                        value = volume,
                        valueRange = 0f..1.5f,
                        valueLabel = "${(volume * 100).toInt()}%",
                        onValueChange = { onVolumeChange(pad, it) },
                        onReset = { onVolumeChange(pad, DEFAULT_PAD_VOLUME) },
                        resetDescription = "Reset volume PAD $pad ke default"
                    )
                    PadParamRow(
                        label = "Tune",
                        value = tune,
                        valueRange = -12f..12f,
                        valueLabel = (if (tune > 0f) "+" else "") + "${tune.toInt()}st",
                        onValueChange = { onTuneChange(pad, it) },
                        onReset = { onTuneChange(pad, DEFAULT_PAD_TUNE) },
                        resetDescription = "Reset tune PAD $pad ke default"
                    )
                    PadParamRow(
                        label = "Rev",
                        value = reverb,
                        valueRange = 0f..1f,
                        valueLabel = "${(reverb * 100).toInt()}%",
                        onValueChange = { onReverbChange(pad, it) },
                        onReset = { onReverbChange(pad, DEFAULT_PAD_REVERB) },
                        resetDescription = "Reset reverb PAD $pad ke default"
                    )

                    Spacer(Modifier.height(6.dp))
                    HorizontalDivider(color = PadLineColor.copy(alpha = 0.4f))
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = ThemeState.accentColor,
                    contentColor = ThemeState.accentTextColor
                )
            ) {
                Text("TUTUP", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
            }
        }
    )
}

// 1 baris slider dipakai bareng buat Volume/Tune/Reverb di PadVolumeDialog - biar
// ketiganya konsisten tampilannya (label pendek di kiri, slider di tengah, nilai +
// tombol reset di kanan) tanpa nulis Row yang sama 3x dengan cuma beda parameter.
@Composable
private fun PadParamRow(
    label: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    valueLabel: String,
    onValueChange: (Float) -> Unit,
    onReset: () -> Unit,
    resetDescription: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            label,
            color = TextDim,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.sp,
            modifier = Modifier.width(34.dp)
        )
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = ThemeState.accentColor,
                activeTrackColor = ThemeState.accentColor,
                inactiveTrackColor = CtrlPanelColor
            ),
            modifier = Modifier.weight(1f)
        )
        Text(
            valueLabel,
            color = TextDim,
            fontSize = 11.sp,
            modifier = Modifier.width(40.dp)
        )
        IconButton(
            onClick = onReset,
            modifier = Modifier.size(26.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.RestartAlt,
                contentDescription = resetDescription,
                tint = TextDim,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}
