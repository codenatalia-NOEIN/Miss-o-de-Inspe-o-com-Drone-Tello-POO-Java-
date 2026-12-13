# Missão de Inspeção com Drone Tello — POO (Java)

Aplicação Java orientada a objetos para planejar, validar, executar e registrar uma missão de inspeção retangular com o drone DJI Tello (SDK 1.3 via UDP) ou em modo simulado.

## Estrutura do Projeto

```text
src/br/edu/robotica/tello/
├── acao/
│   ├── AcaoDeVoo.java          # Classe abstrata com executar(Drone)
│   ├── Decolar.java
│   ├── Avancar.java
│   ├── GirarDireita.java
│   └── Pousar.java
├── app/
│   └── Main.java               # Execução interativa (Simulado ou Tello Real)
├── drone/
│   ├── Drone.java              # Interface comum
│   ├── DroneSimulado.java      # Simulador com posição, orientação, bateria e falhas
│   └── DroneTello.java         # Integração UDP (192.168.10.1:8889) - SDK 1.3
├── excecao/
│   ├── ComunicacaoDroneException.java
│   └── ValidacaoMissaoException.java
├── missao/
│   └── Missao.java             # Lista polimórfica de ações e validações pré-voo
├── relatorio/
│   └── RelatorioMissao.java    # Registro e exportação em .txt e .csv
└── test/
    └── TestesAceitacao.java    # Os 4 cenários de aceitação do enunciado
```

## Como Compilar

Na raiz do projeto (`missao-tello-poo/`):

```bash
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name "*.java")
```

*(No Windows PowerShell:)*

```powershell
mkdir -Force out | Out-Null
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse -Filter *.java src | ForEach-Object { $_.FullName })
```

## Como Executar

### 1. Modo Simulado ou Tello Real (`Main`)

```bash
java -cp out br.edu.robotica.tello.app.Main
```

- **Modo Simulado (`1`)**: informe a bateria inicial (`0` a `100%`), as dimensões do retângulo (`20` a `500 cm`) e confirme antes da decolagem.
- **Modo Tello Real (`2`)**: conecte o computador à rede Wi-Fi do drone Tello (`192.168.10.1`), informe as dimensões (`20` a `500 cm`) e confirme antes da decolagem. Todas as entradas são coletadas antes do voo.

Os relatórios são salvos automaticamente na pasta `relatorios/` nos formatos `.txt` e `.csv`.

### 2. Testes de Aceitação (`TestesAceitacao`)

```bash
java -cp out br.edu.robotica.tello.test.TestesAceitacao
```

Executa automaticamente os 4 cenários exigidos:
1. **Missão válida** (`80%` de bateria, `100 × 60 cm` → `320 cm`, retorno à origem e pouso).
2. **Distância inválida** (`10 cm` → identifica a medida incorreta e bloqueia a decolagem).
3. **Limite de bateria** (`29%` recusada com motivo no relatório; `30%` aprovada).
4. **Falha durante o voo** (segundo avanço sem resposta → registrado como `NAO CONFIRMADA`, interrupção do percurso e tentativa de pouso registrada).
