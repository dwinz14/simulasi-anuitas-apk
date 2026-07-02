package com.example.calculator

import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.ceil

data class AmortizationRow(
    val bulan: Int,
    val angsuran: Double,
    val pokok: Double,
    val bunga: Double,
    val sisaPinjaman: Double
)

data class AmortizationResult(
    val rows: List<AmortizationRow>,
    val totalAngsuran: Double,
    val totalPokok: Double,
    val totalBunga: Double
)

data class CreditCalculation(
    val nominalPinjaman: Double,
    val tenorBulan: Int,
    val flatBungaTahunan: Double,
    val flatBungaBulanan: Double,
    val flatAngsuranBulanan: Double,
    val flatTotalBunga: Double,
    val flatAmortisasi: AmortizationResult,
    
    val anuitasBungaTahunan: Double,
    val anuitasBungaBulanan: Double,
    val anuitasAngsuranBulanan: Double,
    val anuitasTotalBunga: Double,
    val anuitasAmortisasi: AmortizationResult
)

object CreditCalculator {

    fun hitungAngsuranFlat(pokok: Double, tenor: Int, bungaTahunan: Double): Pair<Double, Double> {
        val bungaPerBulanAsli = (pokok * (bungaTahunan / 100.0)) / 12.0
        val pokokPerBulanAsli = pokok / tenor
        // Ceil to nearest 100 as per HTML
        val bungaPerBulan = ceil(bungaPerBulanAsli / 100.0) * 100.0
        val pokokPerBulan = ceil(pokokPerBulanAsli / 100.0) * 100.0
        val angsuranBulanan = pokokPerBulan + bungaPerBulan
        val totalBunga = bungaPerBulan * tenor
        return Pair(angsuranBulanan, totalBunga)
    }

    fun hitungAngsuranAnuitas(pokok: Double, tenor: Int, bungaBulananPersen: Double): Pair<Double, Double> {
        if (bungaBulananPersen <= 0) {
            return Pair(pokok / tenor, 0.0)
        }
        val i = bungaBulananPersen / 100.0
        val angsuranBulananAsli = (pokok * (i * (1.0 + i).pow(tenor))) / ((1.0 + i).pow(tenor) - 1.0)
        val angsuranBulanan = Math.round(angsuranBulananAsli).toDouble()
        var sisa = pokok
        var totalBunga = 0.0
        for (j in 1..tenor) {
            val bunga = Math.round(sisa * i).toDouble()
            totalBunga += bunga
            val pokokAngsuran = if (j == tenor) {
                sisa
            } else {
                angsuranBulanan - bunga
            }
            sisa -= pokokAngsuran
        }
        return Pair(angsuranBulanan, totalBunga)
    }

    fun cariBungaAnuitasEkuivalen(pokok: Double, tenor: Int, targetTotalBungaFlat: Double): Double {
        var bawah = 0.0
        var atas = 100.0
        var bungaAnuitasBulanan = 0.0
        val presisi = 0.00001
        val iterasiMaks = 100
        for (i in 0 until iterasiMaks) {
            val tengah = (bawah + atas) / 2.0
            val hasilAnuitas = hitungAngsuranAnuitas(pokok, tenor, tengah)
            val selisihBunga = hasilAnuitas.second - targetTotalBungaFlat
            if (abs(selisihBunga) < presisi) {
                bungaAnuitasBulanan = tengah
                break
            }
            if (selisihBunga < 0) {
                bawah = tengah
            } else {
                atas = tengah
            }
            bungaAnuitasBulanan = tengah
        }
        return bungaAnuitasBulanan * 12.0
    }

    fun generateTabelAmortisasiFlat(pokok: Double, tenor: Int, bungaTahunan: Double): AmortizationResult {
        val rows = mutableListOf<AmortizationRow>()
        var sisaPinjaman = pokok
        val pokokPerBulanAsli = pokok / tenor
        val bungaPerBulanAsli = (pokok * (bungaTahunan / 100.0)) / 12.0
        val pokokPerBulan = ceil(pokokPerBulanAsli / 100.0) * 100.0
        val bungaPerBulan = ceil(bungaPerBulanAsli / 100.0) * 100.0
        val angsuranBulanan = pokokPerBulan + bungaPerBulan

        var totalAngsuran = 0.0
        var totalPokok = 0.0
        var totalBunga = 0.0

        for (bulan in 1..tenor) {
            val pokokSaatIni: Double
            val bungaSaatIni: Double
            val angsuranSaatIni: Double

            if (bulan == tenor) {
                pokokSaatIni = sisaPinjaman
                bungaSaatIni = bungaPerBulan
                angsuranSaatIni = pokokSaatIni + bungaSaatIni
            } else {
                pokokSaatIni = pokokPerBulan
                bungaSaatIni = bungaPerBulan
                angsuranSaatIni = angsuranBulanan
            }

            sisaPinjaman -= pokokSaatIni
            if (abs(sisaPinjaman) < 0.01) sisaPinjaman = 0.0

            totalAngsuran += angsuranSaatIni
            totalPokok += pokokSaatIni
            totalBunga += bungaSaatIni

            rows.add(
                AmortizationRow(
                    bulan = bulan,
                    angsuran = angsuranSaatIni,
                    pokok = pokokSaatIni,
                    bunga = bungaSaatIni,
                    sisaPinjaman = sisaPinjaman
                )
            )
        }

        return AmortizationResult(
            rows = rows,
            totalAngsuran = totalAngsuran,
            totalPokok = totalPokok,
            totalBunga = totalBunga
        )
    }

    fun generateTabelAmortisasiAnuitas(
        pokok: Double,
        tenor: Int,
        bungaBulananPersen: Double,
        angsuranBulananAsli: Double
    ): AmortizationResult {
        val rows = mutableListOf<AmortizationRow>()
        var sisaPinjaman = pokok
        val i = bungaBulananPersen / 100.0
        val angsuranBulanan = Math.round(angsuranBulananAsli).toDouble()

        var totalAngsuran = 0.0
        var totalPokok = 0.0
        var totalBunga = 0.0

        for (bulan in 1..tenor) {
            val bunga = Math.round(sisaPinjaman * i).toDouble()
            val pokokAngsuran: Double
            val angsuran: Double

            if (bulan == tenor) {
                pokokAngsuran = sisaPinjaman
                angsuran = pokokAngsuran + bunga
            } else {
                angsuran = angsuranBulanan
                pokokAngsuran = angsuran - bunga
            }

            sisaPinjaman -= pokokAngsuran
            if (abs(sisaPinjaman) < 0.01) sisaPinjaman = 0.0

            totalAngsuran += angsuran
            totalPokok += pokokAngsuran
            totalBunga += bunga

            rows.add(
                AmortizationRow(
                    bulan = bulan,
                    angsuran = angsuran,
                    pokok = pokokAngsuran,
                    bunga = bunga,
                    sisaPinjaman = sisaPinjaman
                )
            )
        }

        return AmortizationResult(
            rows = rows,
            totalAngsuran = totalAngsuran,
            totalPokok = totalPokok,
            totalBunga = totalBunga
        )
    }

    fun hitungSimulasi(pokok: Double, tenor: Int, bungaTahunan: Double): CreditCalculation {
        val flatPair = hitungAngsuranFlat(pokok, tenor, bungaTahunan)
        val targetTotalBungaFlat = flatPair.second

        val bungaAnuitasEkuivalenTahunanAsli = cariBungaAnuitasEkuivalen(pokok, tenor, targetTotalBungaFlat)
        // Ceiling round to integer as per HTML
        val bungaAnuitasEkuivalenTahunan = ceil(bungaAnuitasEkuivalenTahunanAsli)
        val bungaAnuitasEkuivalenBulanan = bungaAnuitasEkuivalenTahunan / 12.0

        val anuitasPair = hitungAngsuranAnuitas(pokok, tenor, bungaAnuitasEkuivalenBulanan)

        val flatAmortisasi = generateTabelAmortisasiFlat(pokok, tenor, bungaTahunan)
        val anuitasAmortisasi = generateTabelAmortisasiAnuitas(
            pokok = pokok,
            tenor = tenor,
            bungaBulananPersen = bungaAnuitasEkuivalenBulanan,
            angsuranBulananAsli = anuitasPair.first
        )

        return CreditCalculation(
            nominalPinjaman = pokok,
            tenorBulan = tenor,
            
            flatBungaTahunan = bungaTahunan,
            flatBungaBulanan = bungaTahunan / 12.0,
            flatAngsuranBulanan = flatAmortisasi.rows.firstOrNull()?.angsuran ?: flatPair.first,
            flatTotalBunga = flatAmortisasi.totalBunga,
            flatAmortisasi = flatAmortisasi,
            
            anuitasBungaTahunan = bungaAnuitasEkuivalenTahunan,
            anuitasBungaBulanan = bungaAnuitasEkuivalenBulanan,
            anuitasAngsuranBulanan = anuitasAmortisasi.rows.firstOrNull()?.angsuran ?: anuitasPair.first,
            anuitasTotalBunga = anuitasAmortisasi.totalBunga,
            anuitasAmortisasi = anuitasAmortisasi
        )
    }
}
