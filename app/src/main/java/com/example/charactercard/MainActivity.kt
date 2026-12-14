package com.example.charactercard

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

private val AccentOrange = Color(0xFFFF7900)
private val CardBackground = Color(0xFF202020)
private const val TotalPoints = 10

private val avatars = listOf(
    R.drawable.avatar_harry,
    R.drawable.avatar_hermione,
    R.drawable.avatar_ron,
    R.drawable.avatar_drako,
    R.drawable.avatar_dumbldore
)

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            CharacterCardApp()
        }
    }
}

@Composable
private fun CharacterCardApp() {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = AccentOrange,
            onPrimary = Color.Black,
            background = Color.Black,
            surface = Color.Black,
            onSurface = Color.White
        )
    ) {
        Surface(modifier = Modifier.fillMaxSize()) {
            CharacterEditor()
        }
    }
}

@Composable
private fun CharacterEditor() {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var faculty by remember { mutableStateOf("") }
    var avatarIndex by remember { mutableStateOf(0) }

    var charms by remember { mutableStateOf(0) }
    var potions by remember { mutableStateOf(0) }
    var defense by remember { mutableStateOf(0) }
    val pointsLeft = TotalPoints - charms - potions - defense

    var spellInput by remember { mutableStateOf("") }
    var spells by remember { mutableStateOf(emptyList<String>()) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .imePadding(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            CharacterPreview(
                name = name.trim().ifBlank { "Имя персонажа" },
                description = description.trim().ifBlank { "Описание или титул" },
                faculty = faculty.trim().ifBlank { "Факультет" },
                avatarResId = avatars[avatarIndex],
                charms = charms,
                potions = potions,
                defense = defense
            )
        }

        item {
            OutlinedButton(
                onClick = { avatarIndex = (avatarIndex + 1) % avatars.size },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Сменить аватар · ${avatarIndex + 1} из ${avatars.size}")
            }
        }

        item {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Имя") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Описание или титул") },
                maxLines = 3,
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            OutlinedTextField(
                value = faculty,
                onValueChange = { faculty = it },
                label = { Text("Факультет") },
                placeholder = { Text("Например, Гриффиндор") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Text(
                text = "Характеристики · осталось очков: $pointsLeft",
                color = AccentOrange,
                style = MaterialTheme.typography.titleMedium
            )
        }

        item {
            StatRow(
                label = "Чары",
                value = charms,
                canIncrease = pointsLeft > 0,
                onDecrease = { if (charms > 0) charms-- },
                onIncrease = { if (charms + potions + defense < TotalPoints) charms++ }
            )
        }

        item {
            StatRow(
                label = "Зелья",
                value = potions,
                canIncrease = pointsLeft > 0,
                onDecrease = { if (potions > 0) potions-- },
                onIncrease = { if (charms + potions + defense < TotalPoints) potions++ }
            )
        }

        item {
            StatRow(
                label = "Защита",
                value = defense,
                canIncrease = pointsLeft > 0,
                onDecrease = { if (defense > 0) defense-- },
                onIncrease = { if (charms + potions + defense < TotalPoints) defense++ }
            )
        }

        item {
            Text(
                text = "Заклинания",
                color = AccentOrange,
                style = MaterialTheme.typography.titleMedium
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = spellInput,
                    onValueChange = { spellInput = it },
                    label = { Text("Название заклинания") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )

                Button(
                    enabled = spellInput.isNotBlank(),
                    onClick = {
                        val spell = spellInput.trim()
                        if (spell.isNotEmpty()) {
                            spells = spells + spell
                            spellInput = ""
                        }
                    }
                ) {
                    Text("Добавить")
                }
            }
        }

        items(spells) { spell ->
            Text(
                text = spell,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CardBackground, RoundedCornerShape(10.dp))
                    .padding(12.dp)
            )
        }
    }
}

@Composable
private fun CharacterPreview(
    name: String,
    description: String,
    faculty: String,
    avatarResId: Int,
    charms: Int,
    potions: Int,
    defense: Int
) {
    val cardShape = RoundedCornerShape(24.dp)

    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 400.dp)
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(cardShape)
                .border(2.dp, AccentOrange, cardShape)
        ) {
            Image(
                painter = painterResource(id = avatarResId),
                contentDescription = "Портрет персонажа",
                contentScale = ContentScale.Crop,
                alignment = Alignment.Center,
                modifier = Modifier.matchParentSize()
            )

            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            0.00f to Color.Black.copy(alpha = 0.85f),
                            0.35f to Color.Transparent,
                            0.55f to Color.Transparent,
                            1.00f to Color.Black.copy(alpha = 0.95f)
                        )
                    )
            )

            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = name,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.headlineSmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Text(
                    text = faculty,
                    color = Color.Black,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .widthIn(max = 132.dp)
                        .background(AccentOrange, RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = description,
                    color = Color.White,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = Color.Black.copy(alpha = 0.8f),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .padding(vertical = 8.dp)
                ) {
                    CardStat("Чары", charms, Modifier.weight(1f))
                    CardStat("Зелья", potions, Modifier.weight(1f))
                    CardStat("Защита", defense, Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun CardStat(label: String, value: Int, modifier: Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value.toString(),
            color = AccentOrange,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleMedium
        )

        Text(
            text = label,
            color = Color.White,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1
        )
    }
}

@Composable
private fun StatRow(
    label: String,
    value: Int,
    canIncrease: Boolean,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "$label: $value",
            modifier = Modifier.weight(1f)
        )

        OutlinedButton(
            onClick = onDecrease,
            enabled = value > 0
        ) {
            Text("−")
        }

        OutlinedButton(
            onClick = onIncrease,
            enabled = canIncrease
        ) {
            Text("+")
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CharacterCardPreview() {
    CharacterCardApp()
}