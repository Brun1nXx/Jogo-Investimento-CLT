# Rico CLT 4.0

Um jogo para Android que combina **rotina de CLT**, **investimentos fictícios**, **personagem**, **metas** e **personalização**. Trabalhe 20 dias por mês, administre energia e humor, pague despesas, enfrente imprevistos e construa sua carteira.

## APK pronto

O arquivo **`RicoCLT.apk`** é a versão 4.0, gerada e assinada, compatível com Android 6.0 ou superior.

1. Baixe o APK para o celular.
2. Se o Android solicitar, permita a instalação de fontes desconhecidas.
3. Abra o arquivo e toque em **Instalar**.
4. Abra **Rico CLT** na lista de aplicativos.

> Para testar em um aparelho conectado via USB, use `adb install -r RicoCLT.apk`.

O APK de demonstração usa uma chave local de assinatura. Para publicar na Play Store, gere uma chave de release própria.

## Novidades da versão 4.0

- **Cinco abas próprias:** Início, Rotina, Mercado, Metas e Perfil.
- **Personagem com vida:** nome editável, nível, energia, humor e sequência de dias trabalhados.
- **Decisões com consequência:** cansaço reduz o XP do trabalho; lazer recupera energia e o humor, mas custa R$ 100. Férias recuperam mais e reiniciam a sequência.
- **Progresso mais estratégico:** energia, humor, constância, habilidades e equipamentos alteram a recompensa do trabalho.
- **Diário de bordo:** trabalho, cursos, investimentos, projetos, imprevistos, equipamentos e fechamentos de mês ficam registrados.
- **Equipamentos evoluíveis:** quatro níveis, de notebook básico a escritório inteligente, com custo crescente, salário e XP maiores.
- **Mais personalidade:** o perfil reúne personagem, diário, histórico, tutorial, configurações e reinício.

A versão mantém tutorial, metas, conquistas, missões, eventos de CLT e de mercado, seis ativos, histórico, backup, agenda semanal, notificações e três dificuldades.

## Como jogar

- Use **Início** para acompanhar mês, saldo, patrimônio, salário, nível e notícias.
- Toque em **Trabalhar hoje** para avançar um dia e ganhar XP. Observe energia e humor antes de decidir.
- Em **Rotina**, escolha trabalho presencial, home office, férias, horas extras, promoção, curso ou lazer.
- Em **Mercado**, acompanhe o gráfico, compre e venda ativos e abra o relatório da carteira.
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

O backup inclui ativos, histórico, metas, conquistas, missões, projetos, desafios, economia, configurações e os novos dados do personagem e do diário. A importação aceita backups dos formatos 2, 3 e 4. Não é necessário dar permissão de armazenamento ao aplicativo.

## Testes e build

Os testes das regras financeiras, personagem, missões, imprevistos, projetos e backups não precisam de um aparelho Android:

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
