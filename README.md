# Meu Ganho — Calculadora de corridas (Uber, 99, inDriver)

App Android para motoristas de aplicativo calcularem o **ganho real** de cada corrida,
descontando o custo de combustível (e manutenção) com base na **km real**: distância
para buscar o passageiro **+** distância do trajeto.

## Para que serve

Quando a plataforma oferece uma corrida, o motorista digita:

- **Valor da corrida** (R$)
- **Km até buscar** o passageiro
- **Km do trajeto** com o passageiro
- **Tempo** estimado (opcional, para calcular R$/hora)

E o app mostra na hora:

- **Ganho líquido** (valor − combustível − manutenção)
- **Custo de combustível** e distância total
- **Ganho por km** e **ganho por hora** líquidos
- Um indicador **"Vale a pena?"** comparando com o seu ganho mínimo por km

## Como o cálculo funciona

```
km total          = km busca + km trajeto
litros            = km total / consumo do carro (km/L)
custo combustível = litros × preço do combustível (R$/L)
custo manutenção  = km total × custo por km (opcional)
ganho líquido     = valor da corrida − custo combustível − custo manutenção
```

A lógica fica em `domain/CalculadoraGanhos.kt` (Kotlin puro, sem dependências de
Android) e é coberta por testes em `app/src/test/.../CalculadoraGanhosTest.kt`.

## Configuração do veículo

Na aba **Config** você define, uma vez:

- Preço do combustível (R$/L)
- Consumo médio do carro (km/L)
- Custo de manutenção por km (opcional)
- Ganho mínimo por km para a corrida "valer a pena"

Esses valores ficam salvos (DataStore) e são usados em todos os cálculos.

## Histórico

Cada corrida salva vai para a aba **Histórico**, com o total líquido acumulado,
total de km e média de R$/km. Cada registro guarda um *snapshot* dos parâmetros
usados, então alterar a configuração depois não muda o histórico.

## Tecnologias

- **Kotlin** + **Jetpack Compose** (Material 3)
- **Room** (histórico de corridas)
- **DataStore Preferences** (configuração)
- **Navigation Compose** (abas Calculadora / Histórico / Config)
- Arquitetura **MVVM** com `ViewModel` + `StateFlow`
- `minSdk 26` (Android 8.0), `targetSdk 34`

## Como rodar

1. Abra o projeto no **Android Studio** (versão recente — Ladybug ou mais nova).
2. Aguarde o Gradle sincronizar (baixa as dependências).
3. Rode em um emulador ou celular Android com o botão **Run**.

Pela linha de comando (requer o Android SDK configurado em `local.properties`):

```bash
./gradlew assembleDebug   # gera o APK de debug
./gradlew test            # roda os testes unitários da calculadora
```

## Próximos passos (ideias)

- Rastreamento de km por **GPS** (preencher automaticamente busca/trajeto)
- Filtro do histórico por plataforma e por período (dia/semana/mês)
- Meta de ganho diário e gráfico de evolução
- Exportar histórico (CSV)
