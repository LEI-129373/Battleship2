# ⚓ Battleship 2.0

![Java CI with Maven](https://github.com/LEI-129373/Battleship2/actions/workflows/maven.yml/badge.svg)
![Java Version](https://img.shields.io/badge/Java-17%2B-blue)
![License](https://img.shields.io/badge/license-MIT-green)

> A modern take on the classic naval warfare game, designed for the XVII century setting with updated software engineering patterns.

## 🚀 Aplicação em produção (SnapDeploy)

O servidor do jogo está disponível publicamente em:

### 👉 **[https://battleship-tp03-ad4eb.containers.snapdeploy.app](https://battleship-tp03-ad4eb.containers.snapdeploy.app)**

A aplicação é uma **API REST** (Spring Boot), sem página web: ao abrir o URL no navegador aparece uma página de erro, o que é normal. Para jogar contra o servidor, siga o guia [STUDENT_API.md](STUDENT_API.md), começando pelo registo:

```bash
curl -X POST https://battleship-tp03-ad4eb.containers.snapdeploy.app/register \
  -H "Content-Type: application/json" \
  -d '{"playerName":"OSeuNome","callbackUrl":"http://o-seu-ip:9090"}'
```

> ⏱️ **Nota:** o servidor está alojado no plano gratuito do SnapDeploy, por isso adormece após 15 minutos sem uso. O primeiro pedido depois disso pode demorar cerca de 1 minuto a responder.

A imagem Docker usada é [`lei98455/battleship-game:latest`](https://hub.docker.com/r/lei98455/battleship-game), publicada automaticamente no Docker Hub pela pipeline de CI/CD.

# 📼 Vídeo
https://youtu.be/-Jo4VVeibHw

## 👥 Equipa
**Grupo Tp03_LEI-PL-4**

**Nickname:** Tp03_LEI-PL-4  
**Curso:** Licenciatura em Engenharia Informática em Pós-Laboral

| Nome | Nº de Aluno |
|:---:|:---:|
| Aloísio Ferreira | 129373 |
| Carmen González | 98455 |
| Carolina Andrade | 124173 |
| Cíntia Brandão | 123282 |
---

## ⚙️ Integração contínua (GitHub Actions)

O projeto usa o workflow **Java CI with Maven**, definido em [`.github/workflows/maven.yml`](.github/workflows/maven.yml), para executar automaticamente a bateria de testes unitários JUnit.

**Quando é executado**
- Em cada `push` para **qualquer ramo** (incluindo os ramos de trabalho `UnitTests_XXXXXX` e `Refactoring_XXXXXX`);
- Em cada `pull request` dirigido ao ramo `main`.

**O que faz**
1. Cria uma máquina virtual `ubuntu-latest`;
2. Faz checkout do código do repositório;
3. Instala o JDK 21 (distribuição Temurin), com cache das dependências Maven;
4. Executa `mvn -B package`, que compila o projeto e corre todos os testes em `src/test/java` antes de gerar o `.jar`.

**Resultado**
- ✅ Se todos os testes passarem, o workflow termina com sucesso;
- ❌ Se algum teste falhar, o build é interrompido e o workflow falha, sinalizando que a alteração introduziu efeitos colaterais.

O estado da última execução aparece no badge no topo deste ficheiro, e o histórico completo está no separador [Actions](../../actions) do repositório.
