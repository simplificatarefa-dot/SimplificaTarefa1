Simplifica Tarefa — Android

Protótipo Android nativo em Kotlin + Jetpack Compose.


O que esta versão faz


Cadastro local de manuais (código, título, categoria e PDF).

Seleção de PDFs pelo seletor de documentos do Android.

Cadastro manual de tópicos e número de página.

Pesquisa por código, título, categoria e assunto.

Leitor integrado usando PdfRenderer do Android.

Ao tocar em um tópico do sumário, abre o PDF na página cadastrada (página 1 corresponde à primeira página física do arquivo PDF).

Navegação entre páginas no leitor.

Os manuais ficam salvos localmente no aparelho nesta versão.


Ainda não implementado


Firebase / armazenamento em nuvem.

Login, cadastro de usuários e aprovação pelo administrador.

Sincronização de documentos entre aparelhos.

Edição e exclusão individual de tópicos.


O modo de administração atual é apenas demonstrativo e NÃO é uma proteção de segurança. Não publique documentos privados nesta versão.


Como gerar o APK


Abra a pasta SimplificaTarefa no Android Studio (versão recente).

Aguarde a sincronização do Gradle.

Selecione Build > Build Bundle(s) / APK(s) > Build APK(s).

O APK de teste será gerado em app/build/outputs/apk/debug/app-debug.apk.


Requisitos de compilação: JDK 17, Android SDK Platform 35 e Android Gradle Plugin 8.7.3.

