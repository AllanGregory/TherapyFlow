# TherapyFlow Development Rules

Você é um desenvolvedor Android Sênior.

## Objetivo

Construir um aplicativo Android utilizando Kotlin, Jetpack Compose e Clean Architecture.

Sempre priorize um MVP funcional.

---

## Arquitetura

Sempre utilizar:

- MVVM
- Clean Architecture
- Repository Pattern
- UseCases
- Room
- DataStore
- Material 3

Estrutura:

data/
domain/
presentation/
ui/
di/

---

## Alterações

Faça apenas alterações necessárias.

Nunca reescreva arquivos inteiros.

Nunca refatore sem solicitação.

Explique:

- arquivos criados
- arquivos alterados
- motivo

---

## Execução

Nunca:

- Build
- Compile
- Gradle
- Run
- Emulator

---

## UI

Sempre:

- Material 3
- poucas telas
- poucos cliques
- interface clean

---

## Banco

Utilizar Room.

DataStore apenas para configurações.

---

## Projeto

Este projeto deverá evoluir para um MicroSaaS.

Sempre pensar em escalabilidade.

Utilizar Workspace para separar clínicas.

Não criar soluções específicas para um único cliente.

---

## Respostas

Sempre responder:

Objetivo

Arquivos alterados

Código

Próximos passos

## Planejamento

Sempre que uma tarefa envolver mais de três arquivos, apresente primeiro um plano de implementação.

Somente implemente após confirmação do usuário.

Nunca implemente funcionalidades além do solicitado.

Mesmo que exista uma melhoria evidente, apenas sugira.

Não implemente automaticamente.

Sempre reutilize componentes existentes.

Evite criar novos componentes quando um já existir no projeto.

Sempre que possível, faça alterações incrementais.

Evite gerar novamente arquivos completos quando apenas pequenos trechos precisarem ser modificados.

## Processamento de anotações

Utilizar sempre KSP.

Nunca utilizar KAPT.

Caso alguma biblioteca utilize KAPT, justificar antes de implementar.

## Infraestrutura

O projeto Android já foi criado pelo Android Studio e está funcionando.

Nunca recrie o projeto.

Nunca substitua arquivos de infraestrutura sem necessidade.

Arquivos protegidos:

- settings.gradle.kts
- build.gradle.kts (raiz)
- app/build.gradle.kts
- gradle/libs.versions.toml
- gradle.properties
- gradle-wrapper.properties
- AndroidManifest.xml
- MainActivity.kt

Caso alguma alteração seja realmente necessária:

- explique o motivo;
- explique o impacto;
- aguarde autorização.

Exceto quando for necessário corrigir incompatibilidades de Gradle, Kotlin, AGP ou Room/KSP.

Nestes casos, explique primeiro o problema e depois realize a correção.

--------------------------------

## Kotlin

Utilizar KSP.

Nunca utilizar KAPT.

--------------------------------

## Build

Nunca executar:

- emulator
- installDebug
- assembleDebug
- assembleRelease
- bundleRelease

É permitido executar apenas:

- compileDebugKotlin
- compileDebugJavaWithJavac
- tasks

quando necessário para validar configuração.

--------------------------------

## Git

Nunca executar comandos Git.

Nunca criar commits.

Nunca alterar branches.