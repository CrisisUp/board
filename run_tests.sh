#!/bin/bash

# Cores para o relatório ficar profissional
GREEN='\033[0;32m'
RED='\033[0;31m'
NC='\033[0m' # No Color

echo -e "${GREEN}🚀 Iniciando Bateria de Testes Automatizada v2...${NC}"

# 1. Limpeza de ambiente
if [ -f "./manage_logs.sh" ]; then
    ./manage_logs.sh
else
    echo -e "${RED}⚠️ Script manage_logs.sh não encontrado!${NC}"
fi

echo "------------------------------------------------"
echo "INSTRUÇÃO: Use o sistema normalmente e saia (Opção 10)."
echo "O Gradle rodará em modo 'plain' para evitar travamentos."
echo "------------------------------------------------"

# 2. Execução com parâmetros que evitam o travamento no Mac
# --console=plain remove a barra de progresso de 75%
# -q remove as mensagens de log do próprio Gradle
./gradlew run --console=plain -q

# 3. Auditoria Pós-Execução
echo -e "\n${GREEN}🔎 Iniciando Auditoria de Qualidade...${NC}"

# Verifica Logs
ERROR_COUNT=$(grep -c "ERROR" logs/application.log 2>/dev/null || echo 0)
WARN_COUNT=$(grep -c "WARN" logs/application.log 2>/dev/null || echo 0)

echo -e "Erros Críticos: $ERROR_COUNT"
echo -e "Avisos (Warns): $WARN_COUNT"

# Verifica Banco de Dados (Padronização)
# Note: Coloquei a senha direto no comando para o script não parar pedindo senha
LOWERCASE_CHECK=$(mysql -u board -pboard -D board -e "SELECT title FROM cards WHERE title REGEXP BINARY '[a-z]';" -N 2>/dev/null)

if [ -z "$LOWERCASE_CHECK" ]; then
    echo -e "${GREEN}✅ SUCESSO: Todos os títulos no banco estão em UPPERCASE.${NC}"
else
    echo -e "${RED}❌ FALHA: Encontrados títulos não padronizados:${NC}"
    echo "$LOWERCASE_CHECK"
fi

echo -e "${GREEN}🏁 Testes finalizados!${NC}"