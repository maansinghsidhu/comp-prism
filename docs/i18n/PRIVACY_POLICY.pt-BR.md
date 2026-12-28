# Política de Privacidade — CompPrism

**Desenvolvedor:** Northfield Software LTD (Maani Singh)  
**Contato:** support@northfieldsoftware.co.uk  
**Endereço:** 89 Queens Head Road, Birmingham, UK  
**Identificador do Pacote:** `com.northfield.compprism`

## 1. Arquitetura Offline-First e Dados Locais
O CompPrism armazena suas ofertas de emprego, cronogramas de RSU, premissas fiscais e preferências **localmente no seu dispositivo** usando o Android Room e o DataStore. Você pode usar todos os recursos de comparação, modelagem de sensibilidade, exportação PNG/CSV/Markdown e análise offline sem criar uma conta ou se conectar à internet.

## 2. Login Opcional com Google e Backup na Nuvem (Pro)
Se você optar por fazer login com o Google Credential Manager em **Configurações**, o CompPrism se autentica em um locatário isolado (`comp-prism-0e1u6`) no Firebase Authentication e armazena os backups de suas ofertas sincronizados em seus registros do Cloud Firestore protegidos por usuário (`/users/{uid}/...`). Nós não vendemos, alugamos ou compartilhamos seus dados de remuneração com terceiros ou anunciantes.

## 3. Extração de Ofertas com Gemini 2.5 Flash (Pro)
Quando você invoca explicitamente a extração por IA em texto colado, arquivos PDF ou imagens de ofertas como usuário Pro, o conteúdo desse documento é transmitido com segurança para o Firebase AI Logic (`gemini-2.5-flash`) exclusivamente para extrair termos estruturados de remuneração. Nós não usamos suas cartas de proposta para direcionamento de anúncios.

## 4. Faturamento do Google Play
Assinaturas e compras vitalícias são processadas exclusivamente pelo Google Play Billing. O CompPrism nunca coleta ou armazena os dados do seu cartão de pagamento.

## 5. Exclusão de Dados
Você pode excluir qualquer oferta dentro do aplicativo a qualquer momento, ou sair da conta e limpar o armazenamento do app para apagar todos os dados locais. Para solicitar a exclusão de registros de backup opcionais na nuvem, envie um e-mail para `support@northfieldsoftware.co.uk`.
