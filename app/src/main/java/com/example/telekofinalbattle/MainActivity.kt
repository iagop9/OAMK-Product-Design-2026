package com.example.telekofinalbattle

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.telekofinalbattle.ui.theme.TelekoFinalBattleTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Vector

// IMPORTACIONES DE TU LÓGICA JAVA
import com.example.telekofinalbattle.logic.AgenteRL
import com.example.telekofinalbattle.logic.Personaje
import com.example.telekofinalbattle.logic.GuerreroZ
import com.example.telekofinalbattle.logic.Ataque
import com.example.telekofinalbattle.logic.TipoAtaque
import com.example.telekofinalbattle.logic.IAHeuristica

// -----------------------------------------------------
// 1) CONSTANTES Y FUENTES
// -----------------------------------------------------
val GameFont = FontFamily(Font(R.font.bangers_regular, FontWeight.Normal))

enum class Screen { MENU, DIFFICULTY_SELECTION, CHARACTER_SELECTION, BATTLE, RESULT }
enum class Stance { IDLE, ATTACK, HIT }

private const val FRAME_DELAY_MS = 120L

// -----------------------------------------------------
// 2) SPRITES Y DATOS VISUALES
// -----------------------------------------------------
val IMG_PLACEHOLDER = listOf(R.drawable.ic_launcher_foreground)

// GOKU
private val GOKU_IDLE = listOf(R.drawable.goku_37)
private val GOKU_PHYS = listOf(R.drawable.goku_25, R.drawable.goku_26, R.drawable.goku_27)
private val GOKU_KI = listOf(R.drawable.goku_79, R.drawable.goku_80, R.drawable.goku_81, R.drawable.goku_85)
private val GOKU_HIT = listOf(R.drawable.goku_38, R.drawable.goku_40)
// GOKU SSJ
private val GOKU_SSJ_IDLE = listOf(R.drawable.goku_ssj_01, R.drawable.goku_ssj_02)
private val GOKU_SSJ_PHYS = listOf(R.drawable.goku_ssj_12, R.drawable.goku_ssj_13, R.drawable.goku_ssj_14)
private val GOKU_SSJ_KI = listOf(R.drawable.goku_ssj_45, R.drawable.goku_ssj_47, R.drawable.goku_ssj_51, R.drawable.goku_ssj_54)
private val GOKU_SSJ_HIT = listOf(R.drawable.goku_ssj_24, R.drawable.goku_ssj_28)

data class FighterUi(
    val name: String,
    val factory: () -> Personaje,
    val imageRes: Int,
    val animIdle: List<Int>,
    val animPhys: List<Int>,
    val animKi: List<Int>,
    val animHit: List<Int>,
    val animIdleTrans: List<Int> = animIdle,
    val animPhysTrans: List<Int> = animPhys,
    val animKiTrans: List<Int> = animKi,
    val animHitTrans: List<Int> = animHit
) {
    val previewStats: Personaje = factory()
}

// --- LISTA SINCRONIZADA CON TU GUERREROZ.JAVA ---
val sampleFighters: List<FighterUi> = listOf(
    // 1. GOKU
    FighterUi("Goku", { GuerreroZ.crearGoku() }, R.drawable.goku, GOKU_IDLE, GOKU_PHYS, GOKU_KI, GOKU_HIT, GOKU_SSJ_IDLE, GOKU_SSJ_PHYS, GOKU_SSJ_KI, GOKU_SSJ_HIT),

    // 2. VEGETA
    FighterUi("Vegeta", { GuerreroZ.crearVegeta() }, R.drawable.vegeta, listOf(R.drawable.vegeta), listOf(R.drawable.vegeta), listOf(R.drawable.vegeta), listOf(R.drawable.vegeta)),

    // 3. PICCOLO
    FighterUi("Piccolo", { GuerreroZ.crearPiccolo() }, R.drawable.piccolo, listOf(R.drawable.piccolo), listOf(R.drawable.piccolo), listOf(R.drawable.piccolo), listOf(R.drawable.piccolo)),

    // 4. FREEZER
    FighterUi("Freezer", { GuerreroZ.crearFreezer() }, R.drawable.freezer, listOf(R.drawable.freezer), listOf(R.drawable.freezer), listOf(R.drawable.freezer), listOf(R.drawable.freezer)),

    // 5. CELL
    FighterUi("Cell", { GuerreroZ.crearCell() }, R.drawable.cell, listOf(R.drawable.cell), listOf(R.drawable.cell), listOf(R.drawable.cell), listOf(R.drawable.cell)),

    // 6. BROLY
    FighterUi("Broly", { GuerreroZ.crearBroly() }, R.drawable.broly, listOf(R.drawable.broly), listOf(R.drawable.broly), listOf(R.drawable.broly), listOf(R.drawable.broly)),

    // 7. GOHAN
    FighterUi("Gohan", { GuerreroZ.crearGohan() }, R.drawable.gohan, listOf(R.drawable.gohan), listOf(R.drawable.gohan), listOf(R.drawable.gohan), listOf(R.drawable.gohan)),

    // 8. TRUNKS
    FighterUi("Trunks", { GuerreroZ.crearTrunks() }, R.drawable.trunks, listOf(R.drawable.trunks), listOf(R.drawable.trunks), listOf(R.drawable.trunks), listOf(R.drawable.trunks)),

    // 9. YAMCHA (Sustituye a Buu porque tu Java tiene a Yamcha)
    // Asegúrate de tener R.drawable.yamcha o cámbialo por otro temporalmente
    FighterUi("Yamcha", { GuerreroZ.crearYamcha() }, R.drawable.yamcha, listOf(R.drawable.yamcha), listOf(R.drawable.yamcha), listOf(R.drawable.yamcha), listOf(R.drawable.yamcha)),

    // 10. KRILIN (Nombre corregido a crearKrilin con una L)
    FighterUi("Krilin", { GuerreroZ.crearKrilin() }, R.drawable.krillin, listOf(R.drawable.krillin), listOf(R.drawable.krillin), listOf(R.drawable.krillin), listOf(R.drawable.krillin))
)

// -----------------------------------------------------
// 3) MOTOR DE COMBATE
// -----------------------------------------------------
class BattleFighter(val ui: FighterUi) {
    val logic: Personaje = ui.factory()
    var hp by mutableStateOf(logic.vidaActual)
    var ki by mutableStateOf(logic.kiActual)
    var transformed by mutableStateOf(false)
    var stance by mutableStateOf(Stance.IDLE)
    var currentIdle by mutableStateOf(ui.animIdle)
    var currentPhys by mutableStateOf(ui.animPhys)
    var currentKi   by mutableStateOf(ui.animKi)
    var currentHit  by mutableStateOf(ui.animHit)
    var currentSpriteRes by mutableStateOf(currentIdle.first())
    var damageText by mutableStateOf("")
    var showDamage by mutableStateOf(false)
    val isAlive: Boolean get() = hp > 0

    fun syncState() {
        hp = logic.vidaActual
        ki = logic.kiActual
        transformed = logic.estaTransformado()
        if (transformed && currentIdle == ui.animIdle) {
            currentIdle = ui.animIdleTrans; currentPhys = ui.animPhysTrans; currentKi = ui.animKiTrans; currentHit = ui.animHitTrans
        }
    }

    fun toRLVector(): Vector<Double> {
        val v = Vector<Double>()
        v.add(logic.vidaActual.toDouble()); v.add(logic.kiActual.toDouble()); v.add(logic.ataqueFisico.toDouble())
        v.add(logic.ataqueKi.toDouble()); v.add(logic.defensa.toDouble()); v.add(logic.velocidad.toDouble())
        v.add(if (logic.estaTransformado()) 1.0 else 0.0)
        return v
    }
}

fun decidirAtaqueIA(ia: BattleFighter, jugador: BattleFighter, esDificil: Boolean, agente: AgenteRL?): Ataque {
    if (esDificil && agente != null) {
        try {
            val idx = agente.seleccionarAccion(ia.toRLVector())
            return ia.logic.movimientos[idx.coerceIn(0, ia.logic.movimientos.size - 1)]
        } catch (e: Exception) { }
    }
    return IAHeuristica.seleccionarAtaque(ia.logic, jugador.logic)
}

// -----------------------------------------------------
// 4) ACTIVITY PRINCIPAL
// -----------------------------------------------------
class MainActivity : ComponentActivity() {
    private var agenteRL: AgenteRL? = null
    // Usamos el SoundManager que está en SoundManager.kt
    private lateinit var soundManager: SoundManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        agenteRL = AgenteRL.cargarEstadoDesdeAssets(this, "agente_rl_estado.ser")
        soundManager = SoundManager(this)

        // 🎵 MÚSICA DE FONDO 🎵
        soundManager.playMusic(R.raw.they_call_it_power_we_call_it_signal)

        enableEdgeToEdge()
        setContent {
            TelekoFinalBattleTheme {
                var currentScreen by remember { mutableStateOf(Screen.MENU) }
                var isHardMode by remember { mutableStateOf(false) }
                var playerTeam by remember { mutableStateOf<List<FighterUi>>(emptyList()) }
                var enemyTeam by remember { mutableStateOf<List<FighterUi>>(emptyList()) }
                var battleResult by remember { mutableStateOf("") }

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                        when (currentScreen) {
                            Screen.MENU -> MainMenuScreen(
                                onPlayClick = {
                                    soundManager.playUiSound(R.raw.mouse_click_sound)
                                    currentScreen = Screen.DIFFICULTY_SELECTION
                                },
                                onExitClick = { finish() }
                            )
                            Screen.DIFFICULTY_SELECTION -> DifficultySelectionScreen(
                                onEasy = {
                                    soundManager.playUiSound(R.raw.mouse_click_sound)
                                    isHardMode = false; currentScreen = Screen.CHARACTER_SELECTION
                                },
                                onHard = {
                                    soundManager.playUiSound(R.raw.mouse_click_sound)
                                    isHardMode = true; currentScreen = Screen.CHARACTER_SELECTION
                                }
                            )
                            Screen.CHARACTER_SELECTION -> CharacterSelectionScreen(
                                fighters = sampleFighters,
                                soundManager = soundManager,
                                onBack = {
                                    soundManager.playUiSound(R.raw.mouse_click_sound)
                                    currentScreen = Screen.MENU
                                },
                                onConfirm = { pTeam, eTeam ->
                                    soundManager.playUiSound(R.raw.mouse_click_sound)
                                    playerTeam = pTeam; enemyTeam = eTeam; currentScreen = Screen.BATTLE
                                }
                            )
                            Screen.BATTLE -> BattleScreen(
                                playerTeamUi = playerTeam, enemyTeamUi = enemyTeam,
                                isHardMode = isHardMode, agente = agenteRL,
                                soundManager = soundManager,
                                onBattleEnd = { msg -> battleResult = msg; currentScreen = Screen.RESULT }
                            )
                            Screen.RESULT -> ResultScreen(battleResult) {
                                soundManager.playUiSound(R.raw.mouse_click_sound)
                                currentScreen = Screen.MENU
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        soundManager.stopMusic()
    }
}

// -----------------------------------------------------
// 5) UI COMPOSABLES
// -----------------------------------------------------

@Composable
fun MainMenuScreen(onPlayClick: () -> Unit, onExitClick: () -> Unit) {
    Box(Modifier.fillMaxSize()) {
        Image(painter = painterResource(R.drawable.menu), contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
            Text("DRAGON BALL:\nTELEKO BATTLE", style = MaterialTheme.typography.displayMedium, color = Color.Yellow, textAlign = TextAlign.Center, fontFamily = GameFont)
            Spacer(Modifier.height(40.dp))
            Button(onClick = onPlayClick, modifier = Modifier.width(200.dp)) { Text("JUGAR", fontFamily = GameFont) }
            Spacer(Modifier.height(16.dp))
            Button(onClick = onExitClick, modifier = Modifier.width(200.dp)) { Text("SALIR", fontFamily = GameFont) }
        }
    }
}

@Composable
fun DifficultySelectionScreen(onEasy: () -> Unit, onHard: () -> Unit) {
    Box(Modifier.fillMaxSize().background(Color.Black)) {
        Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
            Text("SELECCIONA NIVEL", color = Color.White, style = MaterialTheme.typography.headlineMedium, fontFamily = GameFont)
            Spacer(Modifier.height(40.dp))
            Button(onClick = onEasy, modifier = Modifier.width(220.dp), colors = ButtonDefaults.buttonColors(containerColor = Color.Green)) { Text("FÁCIL", color = Color.Black, fontFamily = GameFont) }
            Spacer(Modifier.height(20.dp))
            Button(onClick = onHard, modifier = Modifier.width(220.dp), colors = ButtonDefaults.buttonColors(containerColor = Color.Red)) { Text("DIFÍCIL (IA)", color = Color.White, fontFamily = GameFont) }
        }
    }
}

@Composable
fun CharacterSelectionScreen(
    fighters: List<FighterUi>,
    soundManager: SoundManager,
    onBack: () -> Unit,
    onConfirm: (List<FighterUi>, List<FighterUi>) -> Unit
) {
    var playerTeam by remember { mutableStateOf<List<FighterUi>>(emptyList()) }
    var enemyTeam by remember { mutableStateOf<List<FighterUi>>(emptyList()) }
    var available by remember { mutableStateOf(fighters) }
    var isPlayerTurn by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("ELIGE TU EQUIPO (3 vs 3)", style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth(), fontFamily = GameFont)
        Text("Tú: ${playerTeam.size}/3  |  IA: ${enemyTeam.size}/3", textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth(), fontFamily = GameFont, fontSize = 18.sp)

        LazyVerticalGrid(columns = GridCells.Fixed(3), modifier = Modifier.weight(1f)) {
            items(fighters) { fighter ->
                val picked = fighter in playerTeam || fighter in enemyTeam
                val enabled = !picked && isPlayerTurn && playerTeam.size < 3

                Card(
                    modifier = Modifier.padding(4.dp).aspectRatio(1f).clickable(enabled = enabled) {
                        soundManager.playUiSound(R.raw.mouse_click_sound)

                        playerTeam = playerTeam + fighter
                        available = available - fighter

                        if (enemyTeam.size < 3) {
                            isPlayerTurn = false
                            scope.launch {
                                delay(500)
                                soundManager.playUiSound(R.raw.mouse_click_sound)
                                val pick = available.random()
                                enemyTeam = enemyTeam + pick
                                available = available - pick

                                if (playerTeam.size == 3 && enemyTeam.size == 3) {
                                    delay(500)
                                    onConfirm(playerTeam, enemyTeam)
                                } else {
                                    isPlayerTurn = true
                                }
                            }
                        }
                    },
                    colors = CardDefaults.cardColors(containerColor = if (picked) Color.Gray else Color.LightGray)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        Image(painter = painterResource(fighter.imageRes), contentDescription = null, modifier = Modifier.weight(1f), contentScale = ContentScale.Fit)
                        Text(fighter.name, style = MaterialTheme.typography.labelLarge, fontFamily = GameFont)
                        Text("HP: ${fighter.previewStats.vidaMaxima}", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }

        Button(onClick = {
            soundManager.playUiSound(R.raw.mouse_click_sound)
            onBack()
        }) { Text("VOLVER", fontFamily = GameFont) }
    }
}

@Composable
fun BattleScreen(playerTeamUi: List<FighterUi>, enemyTeamUi: List<FighterUi>, isHardMode: Boolean, agente: AgenteRL?, soundManager: SoundManager, onBattleEnd: (String) -> Unit) {
    val playerTeam = remember { playerTeamUi.map { BattleFighter(it) } }
    val enemyTeam = remember { enemyTeamUi.map { BattleFighter(it) } }
    var pIdx by remember { mutableStateOf(0) }
    var eIdx by remember { mutableStateOf(0) }
    val player = playerTeam[pIdx]
    val enemy = enemyTeam[eIdx]
    var log by remember { mutableStateOf("¡Combate 3v3!") }
    val scope = rememberCoroutineScope()
    var locked by remember { mutableStateOf(false) }

    fun checkWin() {
        if (playerTeam.none { it.isAlive }) onBattleEnd("¡DERROTA!")
        else if (enemyTeam.none { it.isAlive }) onBattleEnd("¡VICTORIA!")
    }

    fun switch() {
        if (!player.isAlive && playerTeam.any { it.isAlive }) { pIdx = playerTeam.indexOfFirst { it.isAlive }; log="Cambio a ${playerTeam[pIdx].ui.name}" }
        if (!enemy.isAlive && enemyTeam.any { it.isAlive }) { eIdx = enemyTeam.indexOfFirst { it.isAlive }; log="Enemigo cambia" }
        checkWin()
    }

    suspend fun animateAction(attacker: BattleFighter, target: BattleFighter, atk: Ataque) {
        // --- SONIDOS INTELIGENTES ---
        try {
            if (atk.nombre.contains("SSJ") || atk.nombre.contains("Transform")) {
                soundManager.playSfx(R.raw.transformacion_goku, 2.0f)
            } else if (atk.nombre.contains("Kamehameha")) {
                soundManager.playSfx(R.raw.kamehameha, 2.0f)
            } else if (atk.nombre.contains("Final Flash")) {
                soundManager.playSfx(R.raw.vegeta_final_flash, volume = 1.0f)
            } else if (atk.nombre.contains("Cargar")) {
                soundManager.playSfx(R.raw.carga_ki, 1.0f)
            } else if (atk.tipo == TipoAtaque.FISICO) {
                soundManager.playSfx(R.raw.golpe, 1.0f)
            } else if (atk.tipo == TipoAtaque.KI) {
                soundManager.playSfx(R.raw.carga_ki, 1.0f)
            }
        } catch (e: Exception) { }

        val hpAntes = target.logic.vidaActual
        attacker.logic.usarAtaque(atk, target.logic)
        attacker.syncState()
        target.syncState()

        val dano = hpAntes - target.logic.vidaActual
        log = if (dano > 0) "${attacker.ui.name} usa ${atk.nombre} (-$dano)" else "${attacker.ui.name} usa ${atk.nombre}"

        if (dano > 0) {
            target.damageText = "-$dano"
            target.showDamage = true
        } else if (atk.tipo == TipoAtaque.CURA) {
            attacker.damageText = "+${atk.poderBase}"
            attacker.showDamage = true
        }

        val frames = when(atk.tipo) {
            TipoAtaque.KI -> attacker.currentKi
            TipoAtaque.FISICO -> attacker.currentPhys
            else -> null
        }

        if (atk.nombre.contains("SSJ") || atk.nombre.contains("Transform")) {
            delay(800)
            return
        }

        if (frames != null) {
            attacker.stance = Stance.ATTACK
            frames.forEach { attacker.currentSpriteRes = it; delay(FRAME_DELAY_MS) }
        } else delay(500)

        if (atk.tipo == TipoAtaque.KI || atk.tipo == TipoAtaque.FISICO) {
            target.stance = Stance.HIT
            target.currentHit.forEach { target.currentSpriteRes = it; delay(FRAME_DELAY_MS) }
        }

        attacker.stance = Stance.IDLE
        attacker.currentSpriteRes = attacker.currentIdle.first()
        target.stance = Stance.IDLE
        target.currentSpriteRes = target.currentIdle.first()

        delay(500)
        attacker.showDamage = false
        target.showDamage = false
    }

    fun turn(atk: Ataque) {
        if (locked) return
        locked = true
        scope.launch {
            animateAction(player, enemy, atk)
            switch()
            if (player.isAlive && enemy.isAlive) {
                delay(500)
                val iaAtk = decidirAtaqueIA(enemy, player, isHardMode, agente)
                animateAction(enemy, player, iaAtk)
                switch()
            }
            locked = false
        }
    }

    fun changeFighter(index: Int) {
        if (!locked && index != pIdx && playerTeam[index].isAlive) {
            locked = true
            soundManager.playUiSound(R.raw.dbz_teleport)
            scope.launch {
                log = "¡Cambio! Sale ${playerTeam[index].ui.name}"
                delay(500)
                pIdx = index
                if (enemy.isAlive) {
                    delay(500)
                    val iaAtk = decidirAtaqueIA(enemy, playerTeam[pIdx], isHardMode, agente)
                    animateAction(enemy, playerTeam[pIdx], iaAtk)
                }
                locked = false
            }
        }
    }

    Box(Modifier.fillMaxSize()) {
        Image(painter = painterResource(R.drawable.escanario_combate), contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        Column(Modifier.fillMaxSize().padding(16.dp)) {
            EnemyStatus(enemy)

            Box(Modifier.weight(1f).fillMaxWidth()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopEnd) {
                    Image(painter = painterResource(enemy.currentSpriteRes), contentDescription = null, modifier = Modifier.size(180.dp).padding(top=20.dp), contentScale = ContentScale.Fit)
                    if(enemy.showDamage) {
                        Text(
                            text = enemy.damageText,
                            color = if(enemy.damageText.contains("+")) Color.Green else Color.Red,
                            fontSize = 40.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = GameFont,
                            modifier = Modifier.padding(top=80.dp, end=50.dp)
                        )
                    }
                }
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.BottomStart) {
                    Image(painter = painterResource(player.currentSpriteRes), contentDescription = null, modifier = Modifier.size(180.dp).padding(bottom=20.dp), contentScale = ContentScale.Fit)
                    if(player.showDamage) {
                        Text(
                            text = player.damageText,
                            color = if(player.damageText.contains("+")) Color.Green else Color.Red,
                            fontSize = 40.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = GameFont,
                            modifier = Modifier.padding(bottom=150.dp, start=50.dp)
                        )
                    }
                }
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(log, color = Color.White, textAlign = TextAlign.Center, modifier = Modifier.background(Color.Black.copy(0.6f)).padding(8.dp), fontFamily = GameFont, fontSize = 20.sp)
                }
            }

            PlayerStatus(player)
            Spacer(Modifier.height(8.dp))

            Text("CAMBIO:", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = GameFont)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(bottom = 8.dp)) {
                playerTeam.forEachIndexed { index, fighter ->
                    val isActive = index == pIdx; val isDead = !fighter.isAlive
                    Card(
                        modifier = Modifier.size(50.dp).clickable(enabled = !isActive && !isDead) { changeFighter(index) },
                        colors = CardDefaults.cardColors(containerColor = if (isDead) Color.DarkGray else if (isActive) Color.Yellow else Color.White),
                        border = if (isActive) BorderStroke(2.dp, Color.Red) else null
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                            Image(painter = painterResource(fighter.ui.imageRes), contentDescription = null, contentScale = ContentScale.Crop, alpha = if (isDead) 0.5f else 1f)
                        }
                    }
                }
            }

            Column {
                player.logic.movimientos.chunked(2).forEach { r ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        r.forEach { m ->
                            Button(onClick = { turn(m) }, enabled = !locked && player.isAlive, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00695C))) {
                                Text(m.nombre, fontSize = 14.sp, fontFamily = GameFont)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EnemyStatus(f: BattleFighter) {
    Card(colors = CardDefaults.cardColors(containerColor = Color.DarkGray.copy(0.9f))) {
        Row(Modifier.padding(8.dp).fillMaxWidth()) {
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                Text(f.ui.name, color = Color.Red, fontWeight = FontWeight.Bold, fontFamily = GameFont, fontSize = 20.sp)
                LinearProgressIndicator(progress = f.hp / f.logic.vidaMaxima.toFloat(), modifier = Modifier.width(150.dp), color = Color.Red)
                Text("HP: ${f.hp}", color = Color.White, fontSize = 12.sp, fontFamily = GameFont)
            }
        }
    }
}

@Composable
fun PlayerStatus(f: BattleFighter) {
    Card(colors = CardDefaults.cardColors(containerColor = Color.DarkGray.copy(0.9f))) {
        Row(Modifier.padding(8.dp).fillMaxWidth()) {
            Column(Modifier.weight(1f)) {
                Row { Text(f.ui.name, color = Color.Yellow, fontWeight = FontWeight.Bold, fontFamily = GameFont, fontSize = 20.sp); if(f.transformed) Text(" [SSJ]", color = Color.Red, fontFamily = GameFont) }
                LinearProgressIndicator(progress = f.hp / f.logic.vidaMaxima.toFloat(), modifier = Modifier.width(150.dp), color = Color.Green)
                Text("HP: ${f.hp} | Ki: ${f.ki}", color = Color.White, fontSize = 12.sp, fontFamily = GameFont)
            }
        }
    }
}

@Composable
fun ResultScreen(text: String, onBack: () -> Unit) {
    Box(Modifier.fillMaxSize().background(Color.Black), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text, style = MaterialTheme.typography.displayMedium, color = Color.White, fontFamily = GameFont)
            Spacer(Modifier.height(20.dp))
            Button(onClick = onBack) { Text("MENÚ", fontFamily = GameFont) }
        }
    }
}