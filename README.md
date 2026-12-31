# Rico CLT 5.1

Um jogo para Android que combina **rotina de CLT**, **investimentos fictícios**, **personagem**, **metas** e **personalização**. Trabalhe 20 dias por mês, administre energia e humor, pague despesas, enfrente imprevistos e construa sua carteira.

## APK pronto

O arquivo **`RicoCLT.apk`** é a versão **5.1**, gerada e assinada, compatível com Android 6.0 ou superior.

1. Baixe o APK para o celular.
2. Se o Android solicitar, permita a instalação de fontes desconhecidas.
3. Abra o arquivo e toque em **Instalar**.
4. Abra **Rico CLT** na lista de aplicativos.

> **Atualização:** esta compilação de demonstração foi assinada com uma chave local diferente das versões anteriores. Desinstale a versão anterior antes de instalar esta. Exporte um backup antes de desinstalar se quiser guardar a partida anterior. O APK de demonstração usa uma chave local de assinatura; para publicar na Play Store, gere uma chave de release própria.

Para testar em um aparelho conectado via USB, use `adb install -r RicoCLT.apk` somente quando a mesma chave de assinatura for utilizada.

## Novidades da versão 5.1

- **Rotina de CLT expandida:** trabalho presencial, home office, férias, horas extras, cursos, lazer e tempo em família. As férias pagas são limitadas e os dias não pagos aparecem no fechamento.
- **Carreira com requisitos:** promoções exigem nível, habilidade e desempenho; cada cargo altera o salário e o ritmo da rotina.
- **Bem-estar e relacionamentos:** energia, humor, saúde, família e relacionamentos reagem às decisões do jogador.
- **Mercado mais completo:** seletor de ativos, gráfico individual, retorno, volatilidade, rendimentos, dividendos de FII e relatório consolidado com correlação e valor real.
- **Missões e desafios:** progresso por período, recompensas sem duplicidade e desafios reiniciáveis sem repetir prêmios já pagos.
- **Eventos adiados:** escolhas familiares e despesas podem gerar consequências no mês seguinte, sem saldo negativo.
- **Backup formato 5:** salva novos dados de carreira, bem-estar, missões, desafios, eventos e diário, mantendo importação dos formatos 2, 3 e 4.
- **Interface e idiomas:** cinco abas nativas, seletor de ativos e textos em português, inglês e espanhol.
- **Navegação reformulada:** barra inferior com ícones, rótulos em uma linha e atalhos na tela inicial.
- **Resumo financeiro:** visualização rápida de salário, despesas, rendimentos e saldo estimado.
- **Negociação facilitada:** atalhos de quantidade 1, 5, 10 e máximo, considerando a taxa de compra.
- **Usabilidade:** opções de imprevistos em botões roláveis, mensagens separadas e contraste noturno melhorado.

## Como jogar

- Use **Início** para acompanhar mês, saldo, patrimônio, salário, nível e notícias.
- Toque em **Trabalhar hoje** para avançar um dia e ganhar XP. Observe energia e humor antes de decidir.
- Em **Rotina**, escolha trabalho presencial, home office, férias, horas extras, promoção, curso, lazer ou tempo com a família.
- Em **Mercado**, escolha um ativo no seletor, acompanhe o gráfico, compre e venda ativos e abra o relatório da carteira.
- Em **Metas**, acompanhe objetivos, conquistas, missões, projetos e desafios.
- Em **Perfil**, edite o nome, leia o diário e acesse histórico, tutorial, configurações e backup.
- **Fechar mês e pagar contas** calcula salário e extras, debita despesas e credita rendimentos.
- Imprevistos aparecem com escolhas e consequências diferentes.
- O progresso é salvo automaticamente. **Recomeçar do zero** apaga a partida.

## Backup e histórico

1. Toque em **Perfil → Histórico e backup**.
2. Escolha **Ver histórico** para acompanhar a evolução do patrimônio.
3. Escolha **Exportar backup** para salvar uma cópia em um arquivo de texto.
4. Escolha **Importar backup** para restaurar a partida.

O backup inclui ativos, histórico, metas, conquistas, missões, projetos, desafios, economia, configurações e os dados do personagem e do diário. A importação aceita backups dos formatos 2, 3, 4 e 5. Não é necessário dar permissão de armazenamento ao aplicativo.

## Testes e build

Os testes das regras financeiras, personagem, missões, imprevistos, projetos, backups e internacionalização não precisam de um aparelho Android:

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
