# Rico CLT 2.0

Um jogo para Android que combina **rotina de CLT** e **investimentos fictícios**. Trabalhe 20 dias por mês, receive salário proporcional, pague despesas, acompanhe eventos de mercado e construa sua carteira.

## APK pronto

O arquivo **`RicoCLT.apk`** é a versão 2.0, gerada e assinada, compatível com Android 6.0 ou superior.

1. Baixe o APK para o celular.
2. Se o Android solicitar, permita a instalação de fontes desconhecidas.
3. Abra o arquivo e toque em **Instalar**.
4. Abra **Rico CLT** na lista de aplicativos.

> Para testar em um aparelho conectado via USB, use `adb install -r RicoCLT.apk`.

O APK de demonstração usa uma chave local de assinatura. Para publicar na Play Store, gere uma chave de release própria.

## Novidades da versão 2.0

- **Tutorial inicial** em quatro etapas, que também pode ser revisado pelo menu.
- **Metas e conquistas:** reserva de emergência, primeiro investimento, entrada de imóvel, aposentadoria, patrimônio de um milhão, diversificação, nível e tempo de jogo.
- **Eventos de mercado:** crises, altas e notícias que alteram as cotações.
- **Seis ativos:** CDB, ações, FII, Tesouro, Ouro e Cripto fictícia.
- **Rotina CLT completa:** trabalho presencial, home office, férias, horas extras, promoções, aluguel, contas, saúde, seguro e impostos.
- **Histórico mensal com gráfico** e **backup exportável/importável** em arquivo de texto.
- Também incluída: **agenda semanal**, três níveis de dificuldade, notificações do fechamento do mês e opção de texto maior.

## Como jogar

- **Trabalhar hoje** avança um dia, gera XP e mexe com as cotações. Às vezes aparece um bônus.
- Em **Ações da rotina**, você registra férias, home office, horas extras e pedidos de promoção.
- A cada 20 dias de XP você sobe de nível e recebe um salário maior.
- **Fechar mês e pagar contas** calcula salário e extras, debita despesas e credita rendimentos dos ativos.
- Toque em **Comprar** ou **Vender** em cada ativo e informe a quantidade.
- O patrimônio é o saldo em dinheiro somado ao valor atual dos ativos.
- O progresso é salvo automaticamente no aparelho. **Recomeçar do zero** apaga a partida.

## Backup e histórico

1. Toque em **Histórico e backup**.
2. Para ver a evolução, escolha **Ver histórico**.
3. Para guardar uma cópia, escolha **Exportar backup** e selecione um local no celular.
4. Para restaurar, escolha **Importar backup** e selecione o arquivo exportado.

O backup contém a partida, ativos, histórico, metas/conquistas e configurações. Não é necessário dar permissão de armazenamento ao aplicativo.

## Testes e build

Os testes das regras financeiras e de backup não precisam de um aparelho Android:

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
