# Rico CLT

Um jogo simples para Android com dois temas em um só lugar: **rotina de CLT** e **investimentos**. Trabalhe 20 dias por mês, receive salário proporcional, pague aluguel e contas, acompanhe as cotações e compre ou venda CDB, ações e FII.

## APK pronto

O arquivo **`RicoCLT.apk`** é o jogo gerado e assinado, compatível com Android 6.0 ou superior.

1. Baixe o APK para o celular.
2. Se o Android solicitar, permita a instalação de fontes desconhecidas.
3. Abra o arquivo e toque em **Instalar**.
4. Abra **Rico CLT** na lista de aplicativos.

> Para testar em um aparelho conectado via USB, também é possível usar `adb install -r RicoCLT.apk`.

O APK de demonstração usa uma chave local de assinatura. Para publicar na Play Store, gere uma chave de release própria.

## Como jogar

- **Trabalhar hoje** avança um dia, gera XP e mexe com as cotações. Às vezes aparece um bônus.
- A cada 20 dias de XP você sobe de nível e recebe um salário maior.
- **Fechar mês e pagar contas** calcula o salário proporcional aos dias trabalhados, debita aluguel e contas e credita dividendos dos FII.
- Toque em **Comprar** ou **Vender** em cada ativo e informe a quantidade.
- O patrimônio é o saldo em dinheiro somado ao valor atual dos ativos.
- O progresso é salvo automaticamente no aparelho. **Recomeçar do zero** apaga a partida.

## Melhorias futuras

Veja a lista completa em [**SUGESTOES.md**](SUGESTOES.md). Algumas ideias são novos ativos, eventos de mercado, conquistas, metas de aposentadoria e níveis de dificuldade.

## Build do APK

O projeto também contém os arquivos padrão do Android Studio (`settings.gradle`, `build.gradle` e `app/build.gradle`). Para gerar o APK sem Gradle, use o script incluído:

```bash
export ANDROID_HOME=/caminho/para/android-sdk
export JAVA_HOME=/caminho/para/jdk-17
./build_apk.sh
```

O script usa `aapt2`, `javac`, `d8`, `zipalign` e `apksigner`, e grava o resultado em `RicoCLT.apk`. Ele espera o build-tools 34.0.0 e a plataforma Android 34 no SDK.

## Identidade visual

O nome **Rico CLT** e o ícone de gráfico ascendente foram criados especialmente para o jogo. O ícone adaptativo é usado no Android 8.0 ou superior, com imagens PNG para dispositivos mais antigos.
