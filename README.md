# Zyon Mouse Pro

Mapeador Android nativo em Kotlin, com identidade visual própria e interface horizontal. Projeto em desenvolvimento; esta versão é uma base funcional inicial, não um substituto completo de mapeadores comerciais.

## Estado desta versão (0.2.0)

- Aplicativo renomeado para **Zyon Mouse Pro** (com.zyonmouse.pro).
- Atividade principal bloqueada em orientação horizontal.
- Painel inicial com diagnóstico básico dos métodos.
- Detecção de disponibilidade de Root (comando su -c id).
- Verificação do Binder Shizuku e solicitação da permissão oficial.
- Serviço de acessibilidade que recebe eventos de teclas físicas quando o Android os encaminha.
- Mapeamento de tecla para gesto de toque em coordenadas percentuais.
- Editor flutuante e persistência local dos mapeamentos.
- Perfil local nomeável.

## Compilar

Requisitos: Android Studio, JDK 17, Android SDK 35 e conexão com a internet para resolver dependências.

Abra o projeto no Android Studio e execute:

```bash
gradlew assembleDebug
```

No Windows:

```bat
gradlew.bat assembleDebug
```

Saída esperada: app/build/outputs/apk/debug/app-debug.apk.

O arquivo gradlew.bat incluído baixa e prepara Gradle 8.9 na primeira execução no Windows. No Android Studio, abra o projeto e permita a sincronização das dependências.

## Configuração inicial

1. Instale e abra o app.
2. Conceda a permissão de sobreposição nas configurações do Android.
3. Ative manualmente o serviço de acessibilidade Zyon Mouse Pro.
4. Abra o editor flutuante, informe uma tecla e as coordenadas X/Y de 0 a 100.
5. Salve o mapeamento e teste em um aplicativo compatível.

## Métodos e limites técnicos

- **Root:** a versão atual apenas verifica se o comando su consegue executar e retorna UID 0. Ainda não existe backend de injeção de eventos via root.
- **Shizuku:** verifica Binder e pede autorização; ainda não executa comandos de mapeamento por meio do serviço Shizuku.
- **USB / Computer e Wireless:** mostram orientação; não implementam ainda um cliente ADB nem protocolo de ativação.
- **Device-by-Device:** exibe fabricante, modelo e versão/API do Android. A validação funcional por modelo ainda precisa de testes físicos.
- **Mapeamento:** somente teclas físicas encaminhadas ao AccessibilityService e toques pontuais. Mouse relativo, captura de cursor, WASD simultâneo, botões de mouse, scroll e câmera FPS ainda não estão implementados.
- A compatibilidade depende da versão Android, fabricante, jogo e política de acessibilidade. O Android ou o jogo podem bloquear eventos.

## Segurança

O app não altera arquivos do jogo, não injeta código no processo do jogo e não contorna mecanismos antitrapaça. Permissões sensíveis devem ser concedidas manualmente pelo usuário.

## Próximas etapas

1. Testar e corrigir a compilação em Android Studio.
2. Implementar backends reais para Shizuku e Root, com capacidades e permissões explícitas.
3. Projetar transporte USB/ADB Wireless documentado e pareamento seguro.
4. Evoluir o motor para eventos simultâneos e suporte a mouse onde o Android permitir.
5. Criar editor visual com perfis por jogo, escalonamento por resolução e importação/exportação.
6. Criar e validar ícone adaptativo usando a arte oficial fornecida pelo usuário.
7. Testar em aparelhos físicos e publicar APK debug/release após validação.

## Licença e identidade

Nome, interface e implementação do Zyon Mouse Pro são próprios. Não reutiliza logotipos ou recursos proprietários do GG Mouse Pro.
