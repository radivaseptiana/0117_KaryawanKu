package com.example.karyawanku.data.local

import android.content.Intent
import androidx.core.content.FileProvider
import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.StaticLayout
import android.text.TextPaint
import android.util.AtomicFile
import com.example.karyawanku.data.model.RekapData
import com.example.karyawanku.data.model.RekapDetailData
import java.io.File
import java.util.Locale

class PdfReportManager(
    private val context: Context
) {

    private val directory = File(
        context.filesDir,
        "reports"
    )

    private fun periode(bulan: Int, tahun: Int): String {
        return String.format(
            Locale.US,
            "%04d-%02d",
            tahun,
            bulan
        )
    }

    // Nama file rekap seluruh karyawan yang ditampilkan
    fun namaFileRekap(bulan: Int, tahun: Int): String {
        return "Rekap_Absensi_${periode(bulan, tahun)}.pdf"
    }

    // Nama file rekap seorang karyawan
    fun namaFileDetail(
        nik: String,
        bulan: Int,
        tahun: Int
    ): String {

        require(nik.matches(Regex("[0-9]{5,20}")))

        return "Rekap_${nik}_${periode(bulan, tahun)}.pdf"
    }

    private fun getFile(namaFile: String): File {

        require(
            namaFile.matches(
                Regex("[A-Za-z0-9_-]+\\.pdf")
            )
        )

        return File(directory, namaFile)
    }

    // Memeriksa apakah laporan sudah tersedia
    fun exists(namaFile: String): Boolean {
        return getFile(namaFile).exists()
    }

    // Menampilkan daftar laporan tersimpan
    fun getReports(): List<File> {

        return directory.listFiles()
            ?.filter {
                it.isFile && it.extension == "pdf"
            }
            ?.sortedByDescending {
                it.lastModified()
            }
            .orEmpty()
    }

    // Menghapus laporan tersimpan
    fun deleteReport(namaFile: String): Boolean {
        return getFile(namaFile).delete()
    }
    // Membuka laporan menggunakan aplikasi pembaca PDF
    fun openReport(file: File): Boolean {

        return try {

            val target = getFile(file.name)

            if (!target.isFile ||
                target.canonicalFile != file.canonicalFile
            ) {
                return false
            }

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                target
            )

            val intent = Intent(Intent.ACTION_VIEW).apply {

                setDataAndType(
                    uri,
                    "application/pdf"
                )

                addFlags(
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )

                addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK
                )
            }

            context.startActivity(intent)

            true

        } catch (error: Exception) {
            false
        }
    }

    // Ekspor rekap absensi
    fun exportRekap(
        bulan: Int,
        tahun: Int,
        daftarRekap: List<RekapData>,
        overwrite: Boolean = false
    ): File {

        return createPdf(
            namaFile = namaFileRekap(bulan, tahun),
            judul = "REKAP ABSENSI KARYAWAN",
            periode = periode(bulan, tahun),
            overwrite = overwrite
        ) { writer ->

            daftarRekap.forEachIndexed { index, rekap ->

                writer.addBlock(
                    title = "${index + 1}. ${rekap.nama}",

                    body = """
                        NIK: ${rekap.nik}
                        Hadir: ${rekap.hadir} | Terlambat: ${rekap.terlambat}
                        Izin: ${rekap.izin} | Sakit: ${rekap.sakit}
                        Total absensi: ${rekap.totalAbsensi} hari
                    """.trimIndent()
                )
            }

            writer.addBlock(
                title = "Jumlah Karyawan",
                body = "${daftarRekap.size} karyawan"
            )
        }
    }

    // Ekspor detail rekap seorang karyawan
    fun exportDetail(
        bulan: Int,
        tahun: Int,
        detail: RekapDetailData,
        overwrite: Boolean = false
    ): File {

        return createPdf(
            namaFile = namaFileDetail(
                detail.karyawan.nik,
                bulan,
                tahun
            ),

            judul = "DETAIL REKAP ABSENSI",
            periode = periode(bulan, tahun),
            overwrite = overwrite

        ) { writer ->

            writer.addBlock(
                title = "Identitas Karyawan",

                body = """
                    Nama: ${detail.karyawan.nama}
                    NIK: ${detail.karyawan.nik}
                """.trimIndent()
            )

            writer.addBlock(
                title = "Ringkasan Absensi",

                body = """
                    Hadir: ${detail.ringkasan.hadir} hari
                    Terlambat: ${detail.ringkasan.terlambat} hari
                    Izin: ${detail.ringkasan.izin} hari
                    Sakit: ${detail.ringkasan.sakit} hari
                    Total: ${detail.ringkasan.totalAbsensi} hari
                """.trimIndent()
            )

            detail.riwayat.forEach { absensi ->

                writer.addBlock(
                    title = absensi.tanggal,

                    body = """
                        Status: ${absensi.status}
                        Jam masuk: ${absensi.jamMasuk?.take(5) ?: "-"}
                        Jam pulang: ${absensi.jamPulang?.take(5) ?: "-"}
                        Keterangan: ${absensi.keterangan ?: "-"}
                    """.trimIndent()
                )
            }

            if (detail.riwayat.isEmpty()) {
                writer.addBlock(
                    title = "Riwayat Absensi",
                    body = "Tidak ada riwayat absensi."
                )
            }
        }
    }

    // Membuat dan menyimpan dokumen PDF
    private fun createPdf(
        namaFile: String,
        judul: String,
        periode: String,
        overwrite: Boolean,
        content: (ReportWriter) -> Unit
    ): File {

        check(directory.isDirectory || directory.mkdirs()) {
            "Folder laporan gagal dibuat"
        }

        val file = getFile(namaFile)

        check(!file.exists() || overwrite) {
            "Laporan sudah tersedia"
        }

        val document = PdfDocument()

        try {

            val writer = ReportWriter(
                document,
                judul,
                periode
            )

            try {
                content(writer)
            } finally {
                writer.finish()
            }

            val atomicFile = AtomicFile(file)
            val output = atomicFile.startWrite()

            try {
                document.writeTo(output)
                atomicFile.finishWrite(output)

            } catch (error: Exception) {
                atomicFile.failWrite(output)
                throw error
            }

            return file

        } finally {
            document.close()
        }
    }
}

// Mengatur isi dan pergantian halaman PDF
private class ReportWriter(
    private val document: PdfDocument,
    private val judul: String,
    private val periode: String
) {

    private var page: PdfDocument.Page? = null
    private var pageNumber = 0
    private var y = 105f

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    init {
        newPage()
    }

    // Membuat halaman ukuran A4
    private fun newPage() {

        finish()

        pageNumber++

        val pageInfo = PdfDocument.PageInfo.Builder(
            595,
            842,
            pageNumber
        ).create()

        val currentPage = document.startPage(pageInfo)

        page = currentPage

        val canvas = currentPage.canvas

        paint.color = Color.rgb(22, 73, 214)
        paint.textSize = 20f
        paint.typeface = Typeface.DEFAULT_BOLD

        canvas.drawText(
            "KaryawanKu",
            40f,
            40f,
            paint
        )

        paint.color = Color.BLACK
        paint.textSize = 15f

        canvas.drawText(
            judul,
            40f,
            62f,
            paint
        )

        paint.textSize = 11f
        paint.typeface = Typeface.DEFAULT

        canvas.drawText(
            "Periode: $periode",
            40f,
            80f,
            paint
        )

        canvas.drawText(
            "Halaman $pageNumber",
            470f,
            80f,
            paint
        )

        paint.color = Color.LTGRAY

        canvas.drawLine(
            40f, 90f,
            555f, 90f,
            paint
        )

        y = 105f
    }

    // Membuat teks yang dapat berpindah baris
    private fun createLayout(
        text: String,
        size: Float,
        bold: Boolean
    ): StaticLayout {

        val textPaint = TextPaint(
            Paint.ANTI_ALIAS_FLAG
        ).apply {

            textSize = size
            color = Color.BLACK

            typeface = if (bold) {
                Typeface.DEFAULT_BOLD
            } else {
                Typeface.DEFAULT
            }
        }

        return StaticLayout.Builder.obtain(
            text,
            0,
            text.length,
            textPaint,
            515
        ).build()
    }

    // Menambahkan bagian isi laporan
    fun addBlock(title: String, body: String) {

        val titleLayout = createLayout(
            title, 13f, true
        )

        val bodyLayout = createLayout(
            body, 11f, false
        )

        val height =
            titleLayout.height + bodyLayout.height + 24

        // Pindah halaman jika ruang tidak cukup
        if (y + height > 800f) {
            newPage()
        }

        val canvas = page?.canvas ?: return

        canvas.save()
        canvas.translate(40f, y)
        titleLayout.draw(canvas)
        canvas.restore()

        y += titleLayout.height + 5f

        canvas.save()
        canvas.translate(40f, y)
        bodyLayout.draw(canvas)
        canvas.restore()

        y += bodyLayout.height + 19f
    }

    fun finish() {

        page?.let {
            document.finishPage(it)
        }

        page = null
    }
}