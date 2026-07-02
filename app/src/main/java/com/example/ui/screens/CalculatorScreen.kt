package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.CreditViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorScreen(
    viewModel: CreditViewModel,
    onNavigateToDetail: () -> Unit,
    modifier: Modifier = Modifier
) {
    val nominal by viewModel.nominalInput.collectAsState()
    val tenor by viewModel.tenorInput.collectAsState()
    val bunga by viewModel.bungaInput.collectAsState()
    val result by viewModel.calculationResult.collectAsState()

    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFFDF8F6)) // Warm elegant light beige background
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Header Section
        HeaderSection()

        // Bento Inputs Section
        Text(
            text = "Parameter Simulasi",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0F172A)
            ),
            modifier = Modifier.padding(horizontal = 4.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Nominal Pinjaman (Spans left side)
            Box(
                modifier = Modifier
                    .weight(1.8f)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.White)
                    .borderAndShadow()
                    .padding(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccountBalanceWallet,
                            contentDescription = null,
                            tint = Color(0xFF6750A4),
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "PINJAMAN (RP)",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF64748B),
                                letterSpacing = 0.5.sp
                            )
                        )
                    }

                    OutlinedTextField(
                        value = nominal,
                        onValueChange = { viewModel.onNominalChanged(it) },
                        textStyle = TextStyle(
                            color = Color.Black
                        ),
                        placeholder = { Text("0") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Next
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF6750A4),
                            unfocusedBorderColor = Color(0xFFE2E8F0),
                            focusedContainerColor = Color(0xFFF8FAFC),
                            unfocusedContainerColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("nominal_input"),
                        prefix = {
                            Text(
                                "Rp ",
                                style = TextStyle(fontWeight = FontWeight.Bold, color = Color(0xFF64748B))
                            )
                        }
                    )
                }
            }

            // Tenor (Right Side)
            Box(
                modifier = Modifier
                    .weight(1.2f)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.White)
                    .borderAndShadow()
                    .padding(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = null,
                            tint = Color(0xFF3B82F6),
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "TENOR",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF64748B),
                                letterSpacing = 0.5.sp
                            )
                        )
                    }

                    OutlinedTextField(
                        value = tenor,
                        onValueChange = { viewModel.onTenorChanged(it) },
                        textStyle = TextStyle(
                            color = Color.Black
                        ),
                        placeholder = { Text("12") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Next
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF3B82F6),
                            unfocusedBorderColor = Color(0xFFE2E8F0),
                            focusedContainerColor = Color(0xFFF8FAFC),
                            unfocusedContainerColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tenor_input"),
                        suffix = { Text("Bln", style = TextStyle(color = Color(0xFF64748B))) }
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Suku Bunga Flat Card
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.White)
                    .borderAndShadow()
                    .padding(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Percent,
                            contentDescription = null,
                            tint = Color(0xFFF97316),
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "BUNGA FLAT (% P.A.)",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF64748B),
                                letterSpacing = 0.5.sp
                            )
                        )
                    }

                    OutlinedTextField(
                        value = bunga,
                        onValueChange = { viewModel.onBungaChanged(it) },
                        textStyle = TextStyle(
                            color = Color.Black
                        ),
                        placeholder = { Text("15") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                focusManager.clearFocus()
                                viewModel.calculateSimulasi()
                            }
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFFF97316),
                            unfocusedBorderColor = Color(0xFFE2E8F0),
                            focusedContainerColor = Color(0xFFF8FAFC),
                            unfocusedContainerColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("bunga_input"),
                        suffix = { Text("%", style = TextStyle(color = Color(0xFF64748B))) }
                    )
                }
            }
        }

        // Action Buttons Row (Hitung & Reset)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Reset Button
            Button(
                onClick = {
                    focusManager.clearFocus()
                    viewModel.resetInputs()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFFFE4E6),
                    contentColor = Color(0xFFBE123C)
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp)
                    .testTag("reset_button")
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Default.Refresh, contentDescription = null)
                    Text("Reset", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }

            // Hitung Button
            Button(
                onClick = {
                    focusManager.clearFocus()
                    viewModel.calculateSimulasi()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF6750A4),
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .weight(2f)
                    .height(56.dp)
                    .testTag("submit_button")
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Default.Calculate, contentDescription = null)
                    Text("Hitung Simulasi", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }
        }

        // Calculation Results Block
        if (result != null) {
            val data = result!!
            Text(
                text = "Hasil Perbandingan",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F172A)
                ),
                modifier = Modifier.padding(horizontal = 4.dp).padding(top = 8.dp)
            )

            // Flat Result Bento Card (Spans left or stacked)
            ResultBentoCard(
                title = "SKEMA FLAT",
                rateLabel = "Suku Bunga p.a.",
                rateValue = viewModel.formatPersen(data.flatBungaTahunan),
                monthlyRateLabel = "Suku Bunga /bulan",
                monthlyRateValue = viewModel.formatPersenBunga(data.flatBungaBulanan),
                installmentLabel = "Angsuran / Bulan",
                installmentValue = viewModel.formatRupiah(data.flatAngsuranBulanan),
                totalInterestLabel = "Total Bunga",
                totalInterestValue = viewModel.formatRupiah(data.flatTotalBunga),
                themeColor = Color(0xFF6750A4),
                backgroundColor = Color(0xFFF7EDFF),
                borderColor = Color(0xFFE8DEF8),
                icon = Icons.Default.AccountBalance
            )

            // Annuity Result Bento Card (Soft Emerald/Teal)
            ResultBentoCard(
                title = "SKEMA ANUITAS (EKUIVALEN)",
                rateLabel = "Suku Bunga p.a.",
                rateValue = viewModel.formatPersen(data.anuitasBungaTahunan),
                monthlyRateLabel = "Suku Bunga /bulan",
                monthlyRateValue = viewModel.formatPersenBunga(data.anuitasBungaBulanan),
                installmentLabel = "Angsuran / Bulan",
                installmentValue = viewModel.formatRupiah(data.anuitasAngsuranBulanan),
                totalInterestLabel = "Total Bunga",
                totalInterestValue = viewModel.formatRupiah(data.anuitasTotalBunga),
                themeColor = Color(0xFF0F766E),
                backgroundColor = Color(0xFFF0FDFA),
                borderColor = Color(0xFFCCFBF1),
                icon = Icons.Default.TrendingUp,
                badge = "Ekuivalen"
            )

            // View Amortization Navigation Bento Card (Slate Dark)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFF0F172A))
                    .clickable { onNavigateToDetail() }
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFF1E293B)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Analytics,
                                contentDescription = null,
                                tint = Color.White
                            )
                        }

                        Column {
                            Text(
                                text = "Lihat Detail Angsuran",
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            )
                            Text(
                                text = "Tabel Amortisasi Lengkap",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = Color(0xFF94A3B8)
                                )
                            )
                        }
                    }

                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun HeaderSection() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF6750A4).copy(alpha = 0.1f))
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Text(
                text = "BPR ARTHA PAMENANG",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF6750A4),
                    letterSpacing = 1.sp
                )
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Simulasi Kredit",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF0F172A),
                textAlign = TextAlign.Center
            )
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Bandingkan skema perhitungan angsuran Flat dengan Anuitas (Aplikasi ini digunakan sebagai pendukung, tetap gunakan simulasi dari website https://simulasikreditap.rf.gd/)",
            style = MaterialTheme.typography.bodyMedium.copy(
                color = Color(0xFF64748B),
                textAlign = TextAlign.Center
            ),
            modifier = Modifier.padding(horizontal = 16.dp)
        )
    }
}

@Composable
fun ResultBentoCard(
    title: String,
    rateLabel: String,
    rateValue: String,
    monthlyRateLabel: String,
    monthlyRateValue: String,
    installmentLabel: String,
    installmentValue: String,
    totalInterestLabel: String,
    totalInterestValue: String,
    themeColor: Color,
    backgroundColor: Color,
    borderColor: Color,
    icon: ImageVector,
    badge: String? = null
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(backgroundColor)
            .border(width = 1.dp, color = borderColor, shape = RoundedCornerShape(28.dp))
            .padding(20.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            // Card Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = themeColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Black,
                            color = themeColor,
                            letterSpacing = 0.5.sp
                        )
                    )
                }

                if (badge != null) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(themeColor)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = badge,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        )
                    }
                }
            }

            HorizontalDivider(color = themeColor.copy(alpha = 0.15f), thickness = 1.dp)

            // Grid Items
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ResultRow(label = rateLabel, value = rateValue, valueColor = Color(0xFF0F172A))
                ResultRow(label = monthlyRateLabel, value = monthlyRateValue, valueColor = Color(0xFF0F172A))
                
                ResultRow(
                    label = installmentLabel,
                    value = installmentValue,
                    valueColor = themeColor,
                    isHighlight = true
                )
                
                ResultRow(label = totalInterestLabel, value = totalInterestValue, valueColor = themeColor)
            }
        }
    }
}

@Composable
fun ResultRow(
    label: String,
    value: String,
    valueColor: Color,
    isHighlight: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = Color(0xFF475569)
            )
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontWeight = if (isHighlight) FontWeight.Black else FontWeight.Bold,
                color = valueColor,
                fontSize = if (isHighlight) 18.sp else 16.sp
            )
        )
    }
}

// Custom Modifier extension to build cohesive, smooth borders and clean modern shadows
@Composable
fun Modifier.borderAndShadow(): Modifier {
    return this.border(
        width = 1.dp,
        color = Color(0xFFF1F5F9),
        shape = RoundedCornerShape(24.dp)
    )
}
