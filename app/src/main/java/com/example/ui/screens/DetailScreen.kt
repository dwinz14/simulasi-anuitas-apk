package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calculator.AmortizationResult
import com.example.calculator.AmortizationRow
import com.example.ui.CreditViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    viewModel: CreditViewModel,
    modifier: Modifier = Modifier
) {
    val result by viewModel.calculationResult.collectAsState()
    val activeTab by viewModel.activeAmortizationTab.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFFDF8F6))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // App Header
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Tabel Amortisasi",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF0F172A)
                )
            )
            Text(
                text = "Rincian angsuran bulanan pokok dan bunga.",
                style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF64748B))
            )
        }

        if (result == null) {
            // Empty State
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.White)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = Color(0xFF94A3B8),
                        modifier = Modifier.size(48.dp)
                    )
                    Text(
                        text = "Belum Ada Data Simulasi",
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF64748B),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Silakan isi parameter dan tekan 'Hitung Simulasi' di tab Kalkulator.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF94A3B8),
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            val data = result!!

            // Segmen Kontrol Tab (Bento Style Segmented Control)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFFE2E8F0))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf("Angsuran Flat", "Angsuran Anuitas").forEachIndexed { index, title ->
                    val isSelected = activeTab == index
                    val containerColor = if (isSelected) {
                        if (index == 0) Color(0xFF6750A4) else Color(0xFF0F766E)
                    } else {
                        Color.Transparent
                    }
                    val contentColor = if (isSelected) Color.White else Color(0xFF475569)

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(containerColor)
                            .clickable { viewModel.setAmortizationTab(index) }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = contentColor
                            )
                        )
                    }
                }
            }

            // Summary Brief
            val selectedAmortization = if (activeTab == 0) data.flatAmortisasi else data.anuitasAmortisasi
            val accentColor = if (activeTab == 0) Color(0xFF6750A4) else Color(0xFF0F766E)
            val accentBgColor = if (activeTab == 0) Color(0xFFF7EDFF) else Color(0xFFF0FDFA)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(accentBgColor)
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "TOTAL ANGSURAN",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = accentColor
                            )
                        )
                        Text(
                            text = viewModel.formatRupiah(selectedAmortization.totalAngsuran),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Black,
                                color = accentColor
                            )
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "TOTAL BUNGA",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = accentColor
                            )
                        )
                        Text(
                            text = viewModel.formatRupiah(selectedAmortization.totalBunga),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Black,
                                color = accentColor
                            )
                        )
                    }
                }
            }

            // Scrollable Amortization Table Block
            val horizontalScrollState = rememberScrollState()

            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.White)
                    .borderAndShadow()
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Header Row (Fixed)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (activeTab == 0) Color(0xFF6750A4) else Color(0xFF0F766E))
                            .horizontalScroll(horizontalScrollState)
                            .padding(vertical = 12.dp, horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        TableCell(text = "Bln", weight = 0.5f, header = true)
                        TableCell(text = "Angsuran", weight = 1.3f, header = true)
                        TableCell(text = "Pokok", weight = 1.3f, header = true)
                        TableCell(text = "Bunga", weight = 1.3f, header = true)
                        TableCell(text = "Sisa Pinjaman", weight = 1.5f, header = true)
                    }

                    // Content Rows (Scrollable)
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        items(selectedAmortization.rows) { row ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(horizontalScrollState)
                                    .padding(vertical = 10.dp, horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                TableCell(text = row.bulan.toString(), weight = 0.5f)
                                TableCell(text = viewModel.formatRupiah(row.angsuran), weight = 1.3f)
                                TableCell(text = viewModel.formatRupiah(row.pokok), weight = 1.3f)
                                TableCell(text = viewModel.formatRupiah(row.bunga), weight = 1.3f)
                                TableCell(text = viewModel.formatRupiah(row.sisaPinjaman), weight = 1.5f)
                            }
                            HorizontalDivider(color = Color(0xFFF1F5F9))
                        }
                    }

                    // Total Row (Fixed Footer)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (activeTab == 0) Color(0xFF0F172A) else Color(0xFF042F2E))
                            .horizontalScroll(horizontalScrollState)
                            .padding(vertical = 12.dp, horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        TableCell(text = "TOTAL", weight = 0.5f, header = true)
                        TableCell(text = viewModel.formatRupiah(selectedAmortization.totalAngsuran), weight = 1.3f, header = true)
                        TableCell(text = viewModel.formatRupiah(selectedAmortization.totalPokok), weight = 1.3f, header = true)
                        TableCell(text = viewModel.formatRupiah(selectedAmortization.totalBunga), weight = 1.3f, header = true)
                        TableCell(text = "", weight = 1.5f, header = true)
                    }
                }
            }
        }
    }
}

@Composable
fun RowScope.TableCell(
    text: String,
    weight: Float,
    header: Boolean = false
) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium.copy(
            fontWeight = if (header) FontWeight.Black else FontWeight.Medium,
            color = if (header) Color.White else Color(0xFF334155),
            fontSize = if (header) 12.sp else 13.sp
        ),
        modifier = Modifier
            .weight(weight)
            .widthIn(min = if (weight < 0.8f) 40.dp else 90.dp),
        textAlign = if (weight < 0.8f) TextAlign.Center else TextAlign.Start
    )
}
