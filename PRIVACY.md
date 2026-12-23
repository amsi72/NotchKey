# Politica de Privacidade — NotchKey

**Ultima atualizacao:** 2026  
**Desenvolvedor:** AMSI72 (`amsi72@111072.xyz`)  
**Repositorio:** `https://github.com/amsi72/NotchKey`

## 1. Coleta de Dados

O **NotchKey** e um aplicativo **100% gratuito**, sem anuncios, sem assinaturas, sem rastreadores, sem SDKs de analytics e **sem qualquer telemetria**.

O aplicativo **nao coleta, nao armazena em servidores externos e nao compartilha** nenhum dado pessoal, historico de uso, conteudo de tela ou identificadores do dispositivo.

## 2. Uso do Servico de Acessibilidade (`AccessibilityService`)

O NotchKey utiliza a API de Acessibilidade do Android exclusivamente para:

- Criar uma area tocavel discreta sobre o recorte da camera (entalhe) ou barra de status (`TYPE_ACCESSIBILITY_OVERLAY`) para reconhecer os 5 gestos configurados pelo usuario.
- Executar acoes globais solicitadas diretamente pelo usuario, como captura de tela, menu de energia, aplicativos recentes, bloqueio de tela e rolagem ate o topo.

O servico **nao le senhas, nao grava digitacao, nao monitora mensagens e nao envia informacoes para fora do aparelho**.

## 3. Permissoes Opcionais

Cada permissao extra e solicitada apenas quando o usuario opta por usar o recurso correspondente:

- **Camera e Flash:** lanterna e leitor de QR Code 100% offline (CameraX + ZXing).
- **Modificar configuracoes do sistema (`WRITE_SETTINGS`):** alternancia de rotacao automatica e brilho.
- **Nao Incomodar (`ACCESS_NOTIFICATION_POLICY`):** alternancia de modo silencioso e Nao Incomodar.
- **Internet:** usada exclusivamente para consultar novas versoes no GitHub Releases quando o usuario aciona a verificacao manual ou ativa a verificacao automatica.

## 4. Contato

Duvidas ou sugestoes: `amsi72@111072.xyz`.
