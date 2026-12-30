# Rico CLT 3.0

Um jogo para Android que combina **rotina de CLT**, **investimentos fictícios**, **metas** e **personalização**. Trabalhe 20 dias por mês, pague despesas, enfrente imprevistos e construa sua carteira.

## APK pronto

O arquivo **`RicoCLT.apk`** é a versão 3.0, gerada e assinada, compatível com Android 6.0 ou superior.

1. Baixe o APK para o celular.
2. Se o Android solicitar, permita a instalação de fontes desconhecidas.
3. Abra o arquivo e toque em **Instalar**.
4. Abra **Rico CLT** na lista de aplicativos.

> Para testar em um aparelho conectado via USB, use `adb install -r RicoCLT.apk`.

O APK de demonstração usa uma chave local de assinatura. Para publicar na Play Store, gere uma chave de release própria.

## Novidades da versão 3.0

- **Missões diárias e semanais** com progresso e recompensas em dinheiro.
- **Imprevistos de CLT** com escolhas: demissão, saúde, carro e equipamento.
- **Perfil de investidor** conservador, moderado ou arrojado, alterando a volatilidade.
- **Inflação e taxa básica** atualizadas mensalmente, com valor real do patrimônio.
- **Taxas de compra/venda e imposto sobre ganho de capital**, com resultado líquido.
- **Cursos e habilidades** que consomem um dia, custam dinheiro e melhoram salário e XP.
- **Projetos e sonhos** para carro, viagem, reforma da casa e viagem dos sonhos.
- **Relatório da carteira** com retorno, melhor/pior ativo, risco, taxas e impostos.
- **Desafios de patrimônio** com prazo, recompensas e opção de reinício.
- **Personalização:** tema claro/escuro, som, vibração, texto maior e interface/tutorial em português, inglês e espanhol.

A versão também mantém tutorial, metas, conquistas, eventos de mercado, seis ativos, histórico, backup, agenda semanal, notificações e três dificuldades.

## Como jogar

- **Trabalhar hoje** avança um dia, gera XP e mexe com as cotações.
- Em **Ações da rotina**, registre férias, home office, horas extras, promoção ou faça um curso.
- Imprevistos aparecem com duas opções de decisão e consequências diferentes.
- **Fechar mês e pagar contas** calcula salário e extras, debita despesas e credita rendimentos.
- Use **Missões e recompensas** para resgatar objetivos concluídos.
- Use **Projetos e sonhos** para escolher um objetivo e guardar dinheiro para ele.
- Use **Relatório da carteira** para analisar retorno, risco e resultado financeiro.
- Use **Desafios de patrimônio** para acompanhar prazos e reiniciar os desafios.
- Em **Configurações**, altere perfil, dificuldade, tema, som, vibração, idioma e notificações.
- O progresso é salvo automaticamente. **Recomeçar do zero** apaga a partida.

## Backup e histórico

1. Toque em **Histórico e backup**.
2. Escolha **Ver histórico** para acompanhar a evolução do patrimônio.
3. Escolha **Exportar backup** para salvar uma cópia em um arquivo de texto.
4. Escolha **Importar backup** para restaurar a partida.

O backup inclui ativos, histórico, metas, conquistas, missões, projetos, desafios, economia e configurações. Não é necessário dar permissão de armazenamento ao aplicativo.

## Testes e build

Os testes das regras financeiras, missões, imprevistos, projetos e backups não precisam de um aparelho Android:

```bash
./test_game.sh
```

Para gerar o APK sem Gradle:

```bash
export ANDROID_HOME=/caminho/para/android-sdk
export JAVA_HOME=/caminho/para/jdk-17
./build_apk.sh
```

O script usa `aapt2`, `javac`, `d8`, `zipalign` e `apksigner`, e grava o resultado em `RicoCLT.apk`. Ele espera o build-tools 34.0.0 e a plataforma Android 34 no SDK.

O projeto também contém os arquivos padrão do Android Studio (`settings.gradle`, `build.gradle` e `app/build.gradle`).

## Identidade visual

O nome **Rico CLT** e o ícone de gráfico ascendente foram criados especialmente para o jogo. O ícone adaptativo é usado no Android 8.0 ou superior, com imagens PNG para dispositivos mais antigos.

> Jogo fictício para entretenimento. Não é recomendação de investimento.
