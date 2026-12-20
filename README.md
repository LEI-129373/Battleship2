# ⚓ Battleship 2.0

![Java CI with Maven](https://github.com/LEI-129373/Battleship2/actions/workflows/maven.yml/badge.svg)
![Java Version](https://img.shields.io/badge/Java-17%2B-blue)
![License](https://img.shields.io/badge/license-MIT-green)
![Bónus](https://img.shields.io/badge/B%C3%B3nus-G%20conclu%C3%ADdo-gold)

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

---

## 🏆 Bónus — Operação na nuvem e simulação socio-técnica

| Etapa | Estado | Evidência |
|:---|:---:|:---|
| G.1 – Conta no SnapDeploy | ✅ | Plano gratuito |
| G.2 – Contentor em execução a partir do Docker Hub | ✅ | [URL público](https://battleship-tp03-ad4eb.containers.snapdeploy.app) |
| G.3 – URL no README e no GitHub Pages | ✅ | Secção acima e [GitHub Pages](https://lei-129373.github.io/Battleship2/) |
| G.4 – Exercício inter-grupos | ✅ | Testes ao jogo do **GrupoTP05_LEI-1** |
| G.5 / G.6 – *Bug reports* submetidos | ✅ | [Issues no repositório do TP05](https://github.com/LEI-129329/Battleship2/issues) |
| G.7 – Triagem dos *issues* recebidos | 🔄 | [Issues deste repositório](../../issues) |

### 🤝 Grupo parceiro: GrupoTP05_LEI-1

📦 Repositório testado: **[LEI-129329/Battleship2](https://github.com/LEI-129329/Battleship2)**

Como o grupo parceiro não disponibilizou um URL público, a aplicação foi testada como utilizador final **construindo e executando localmente a imagem Docker** do repositório deles (`docker build --platform linux/amd64` + `docker run -p 8082:8080`). Os pedidos foram enviados à API REST com `curl`, seguindo o contrato do `STUDENT_API.md`: registo, rajadas válidas, tiros repetidos, posições fora do tabuleiro, número errado de tiros, `gameId` inexistente, JSON mal formado, entre outros.

### 🐞 *Issues* submetidos (redigidos com apoio de um LLM)

Cada *issue* segue a estrutura **Passos para Reproduzir · Comportamento Esperado · Comportamento Atual · Ambiente de Teste**.

| Membro | *Issues* submetidos |
|:---|:---|
| Carmen González (98455) | [Ver *issues*](https://github.com/LEI-129329/Battleship2/issues?q=author%3ALEI-98455) — tiros repetidos entre turnos não devolvem `REPEATED`; posição fora do tabuleiro rejeita a rajada inteira |
| Cíntia Brandão (123282) | [Ver *issues*](https://github.com/LEI-129329/Battleship2/issues?q=author%3ALEI-123282) — `shipType` não respeita o contrato da API; imagem Docker não se constrói em ARM64 |
| Aloísio Ferreira (129373) | [Ver *issues*](https://github.com/LEI-129329/Battleship2/issues?q=author%3ALEI-129373) — *endpoint* de teste `/win` ativo em produção; instruções do README incorretas |

### 🔍 Triagem dos *issues* recebidos

O URL da nossa aplicação e o guia [STUDENT_API.md](STUDENT_API.md) foram partilhados com o grupo parceiro. Os *issues* que nos forem submetidos são analisados com apoio de um LLM, a partir da descrição do erro, para identificar as classes ou *commits* recentes que possam estar na origem do problema. A análise fica registada como comentário em cada *issue*, no separador [Issues](../../issues) deste repositório.

---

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
