// Gestao > Cartoes: lista de cartoes RFID, filtros e acoes.
package pt.smartaccess.app.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import pt.smartaccess.app.data.Cartao

// Filtros da lista (estado = null mostra todos)
private enum class FiltroCartoes(val titulo: String, val estado: String?) {
    TODOS("All", null),
    PENDENTES("Pending", "pendente"),
    ATIVOS("Active", "ativo"),
    REVOGADOS("Revoked", "revogado"),
}

// Cartao a associar: um pendente (UID conhecido) ou um novo escrito a mao
private data class AAssociar(val pendente: Cartao?)

// Pesquisa, filtros, lista, botao 'Adicionar cartao' e dialogos (atualiza a cada 15 s)
@Composable
fun CartoesScreen(snackbar: SnackbarHostState, viewModel: CartoesViewModel) {
    // Le o estado do ViewModel (a carregar / erro / dados). Quando muda, o ecra e redesenhado sozinho.
    // 'by' permite usar 'estado' diretamente, em vez de 'estado.value'.
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val utilizadores by viewModel.utilizadores.collectAsStateWithLifecycle()
    // Estado so deste ecra: vazio (null/false) = dialogo fechado; com valor = o dialogo aparece.
    // remember: o valor mantem-se entre redesenhos; mutableStateOf: mudar o valor redesenha o ecra.
    var aAssociar by remember { mutableStateOf<AAssociar?>(null) }
    // Estado so deste ecra: vazio (null/false) = dialogo fechado; com valor = o dialogo aparece.
    // remember: o valor mantem-se entre redesenhos; mutableStateOf: mudar o valor redesenha o ecra.
    var aRevogar by remember { mutableStateOf<Cartao?>(null) }
    // Estado so deste ecra: vazio (null/false) = dialogo fechado; com valor = o dialogo aparece.
    // remember: o valor mantem-se entre redesenhos; mutableStateOf: mudar o valor redesenha o ecra.
    var aApagar by remember { mutableStateOf<Cartao?>(null) }
    var horarios by remember { mutableStateOf<Cartao?>(null) }
    var filtro by rememberSaveable { mutableStateOf(FiltroCartoes.TODOS) }
    // Texto da pesquisa (rememberSaveable: mantem-se mesmo ao rodar o ecra)
    var pesquisa by rememberSaveable { mutableStateOf("") }

    // Mostra na barra de baixo (Snackbar) as mensagens do ViewModel (ex.: 'Cartao apagado' ou um erro)
    MostrarMensagens(viewModel, snackbar)
    // Volta a pedir os dados a API de X em X milissegundos, so enquanto o ecra esta visivel
    AtualizarPeriodicamente(15_000) { viewModel.atualizar() }

    Box(Modifier.fillMaxSize()) {
        // Mostra a roda, o erro ou os dados. viewModel::recarregar = funcao do botao 'Tentar de novo'.
        // O bloco { ... -> } so corre quando ja ha dados; o nome antes da seta sao os dados recebidos da API.
        ConteudoCarregado(estado, viewModel::recarregar) { cartoes ->
            val pendentes = cartoes.count { it.estado == "pendente" }
            // Aplica o filtro escolhido e o texto da pesquisa (contem() ignora acentos e maiusculas)
            val visiveis = cartoes.filter {
                (filtro.estado == null || it.estado == filtro.estado) &&
                    (pesquisa.isBlank() || contem(it.uid, pesquisa) || contem(it.utilizador, pesquisa))
            }
            Column(Modifier.fillMaxSize()) {
                CampoPesquisa(
                    pesquisa, { pesquisa = it }, "Search by UID or name",
                    Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp),
                )
                Row(
                    Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FiltroCartoes.entries.forEach { f ->
                        FilterChip(
                            selected = filtro == f,
                            onClick = { filtro = f },
                            label = {
                                Text(if (f == FiltroCartoes.PENDENTES && pendentes > 0) "${f.titulo} ($pendentes)" else f.titulo)
                            },
                        )
                    }
                }
                when {
                    cartoes.isEmpty() -> EstadoVazio(
                        Icons.Default.Lock, "No cards yet",
                        "Add one by its UID, or tap a new card on a door and it will show up here.",
                    )
                    visiveis.isEmpty() -> EstadoVazio(Icons.Default.Lock, "No cards found")
                    else -> LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, top = 4.dp, end = 16.dp, bottom = 96.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        // Um elemento por item; key = id para o Compose saber qual e qual quando a lista muda
                        items(visiveis, key = { it.id }) { cartao ->
                            CartaoItem(
                                cartao = cartao,
                                donoPerfil = cartao.utilizadorPerfil,
                                // Callback: carregar neste botao so guarda o item na variavel -> aparece o dialogo de confirmacao
                                aoAprovar = { aAssociar = AAssociar(cartao) },
                                // Callback: carregar neste botao so guarda o item na variavel -> aparece o dialogo de confirmacao
                                aoRevogar = { aRevogar = cartao },
                                aoReativar = { viewModel.reativar(cartao) },
                                aoEditarHorarios = { horarios = cartao },
                                // Callback: carregar neste botao so guarda o item na variavel -> aparece o dialogo de confirmacao
                                aoApagar = { aApagar = cartao },
                            )
                        }
                    }
                }
            }
        }
        ExtendedFloatingActionButton(
            onClick = { aAssociar = AAssociar(null) },
            icon = { Icon(Icons.Default.Add, contentDescription = null) },
            text = { Text("Add card") },
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
        )
    }

    // Dialogo: so e desenhado se a variavel tiver valor (?.let = 'se nao for null, faz isto com o valor')
    aAssociar?.let { pedido ->
        DialogoAssociarCartao(
            titulo = if (pedido.pendente != null) "Approve card" else "Add card",
            uidFixo = pedido.pendente?.uid,
            pessoas = utilizadores,
            pessoaInicial = null,
            // Callback: carregar neste botao so guarda o item na variavel -> aparece o dialogo de confirmacao
            aoFechar = { aAssociar = null },
            aoConfirmar = { uid, escolha ->
                // Chama a acao no ViewModel (que faz o pedido a API)
                viewModel.associar(uid, escolha, pedido.pendente)
                // Fecha o dialogo
                aAssociar = null
            },
        )
    }

    // Dialogo: so e desenhado se a variavel tiver valor (?.let = 'se nao for null, faz isto com o valor')
    aRevogar?.let { cartao ->
        AlertDialog(
            // Tocar fora do dialogo ou no botao 'voltar' do telemovel
            onDismissRequest = { aRevogar = null },
            title = { Text("Revoke card?") },
            text = { Text("Card ${cartao.uid} (${cartao.utilizador}) will stop opening doors immediately.") },
            // Botao de confirmar: e aqui que a acao e feita (chama o ViewModel) e o dialogo fecha
            confirmButton = {
                TextButton(onClick = {
                    // Chama a acao no ViewModel (que faz o pedido a API)
                    viewModel.revogar(cartao)
                    // Fecha o dialogo
                    aRevogar = null
                }) { Text("Revoke") }
            },
            // Botao Cancelar: so fecha o dialogo
            dismissButton = { TextButton(onClick = { aRevogar = null }) { Text("Cancel") } },
        )
    }

    // Dialogo: so e desenhado se a variavel tiver valor (?.let = 'se nao for null, faz isto com o valor')
    aApagar?.let { cartao ->
        AlertDialog(
            // Tocar fora do dialogo ou no botao 'voltar' do telemovel
            onDismissRequest = { aApagar = null },
            title = { Text("Delete card?") },
            text = {
                Text(
                    "Card ${cartao.uid}${cartao.utilizador?.let { " ($it)" } ?: ""} and its timetable will be deleted. " +
                        "The access history is kept. If the card is tapped on a door again, it shows up as \"Pending\" once more."
                )
            },
            // Botao de confirmar: e aqui que a acao e feita (chama o ViewModel) e o dialogo fecha
            confirmButton = {
                TextButton(onClick = {
                    // Chama a acao no ViewModel (que faz o pedido a API)
                    viewModel.apagar(cartao)
                    // Fecha o dialogo
                    aApagar = null
                }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
            },
            // Botao Cancelar: so fecha o dialogo
            dismissButton = { TextButton(onClick = { aApagar = null }) { Text("Cancel") } },
        )
    }

    horarios?.let { cartao ->
        DialogoHorarios(
            titulo = "Timetable of ${cartao.uid}",
            permissoes = cartao.permissoes,
            aviso = "Own timetable for this card. With no day selected, the card uses its owner's role timetable.",
            aoFechar = { horarios = null },
            aoGuardar = {
                // Chama a acao no ViewModel (que faz o pedido a API)
                viewModel.guardarHorarios(cartao, it)
                horarios = null
            },
        )
    }
}

// Etiqueta colorida com o estado do cartao
@Composable
fun EtiquetaEstadoCartao(estado: String) {
    // Atalho para as cores do tema (c.primary, c.error...)
    val c = MaterialTheme.colorScheme
    when (estado) {
        "ativo" -> Etiqueta("Active", c.secondaryContainer, c.onSecondaryContainer)
        "revogado" -> Etiqueta("Revoked", c.errorContainer, c.onErrorContainer)
        else -> Etiqueta("Pending", c.tertiaryContainer, c.onTertiaryContainer)
    }
}

// Cartao da lista: UID, dono, estado, horario em vigor e botoes do estado
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CartaoItem(
    cartao: Cartao,
    donoPerfil: String?,
    aoAprovar: () -> Unit,
    aoRevogar: () -> Unit,
    aoReativar: () -> Unit,
    aoEditarHorarios: () -> Unit,
    aoApagar: () -> Unit,
) {
    // Cartao branco de lista (Componentes.kt); 'destaque' pinta o fundo (ex.: ambar para os pendentes)
    CartaoLista(destaque = if (cartao.estado == "pendente") MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f) else null) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Avatar(cartao.utilizador ?: "?", donoPerfil)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(cartao.uid, style = MaterialTheme.typography.titleMedium, fontFamily = FontFamily.Monospace)
                Text(
                    when {
                        cartao.utilizador == null -> "No person assigned"
                        donoPerfil == null -> cartao.utilizador
                        else -> "${cartao.utilizador} - ${if (donoPerfil == "admin") "Admin" else textoPerfil(donoPerfil)}"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            EtiquetaEstadoCartao(cartao.estado)
        }

        Spacer(Modifier.height(8.dp))
        Text(
            when {
                cartao.estado == "pendente" -> "Read at a door on ${formatarData(cartao.criadoEm)}"
                donoPerfil == "admin" -> "Administrator: can enter at any time"
                cartao.permissoes.isNotEmpty() -> "Own timetable: ${textoHorario(cartao.permissoes)}"
                donoPerfil == null -> "Role timetable"
                else -> "Role timetable (${textoPerfil(donoPerfil).lowercase()})"
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(Modifier.height(12.dp))
        // FlowRow: como Row, mas passa os botoes para a linha seguinte quando nao cabem
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            when (cartao.estado) {
                "pendente" -> Button(onClick = aoAprovar) { Text("Assign to someone") }
                "ativo" -> {
                    // O administrador entra sempre: um horario nao teria efeito
                    if (donoPerfil != "admin") OutlinedButton(onClick = aoEditarHorarios) { Text("Timetable") }
                    OutlinedButton(onClick = aoRevogar) { Text("Revoke") }
                }
                "revogado" -> OutlinedButton(onClick = aoReativar) { Text("Reactivate") }
            }
            TextButton(onClick = aoApagar) { Text("Delete", color = MaterialTheme.colorScheme.error) }
        }
    }
}
