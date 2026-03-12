#!/bin/bash

LOG_DIR="./logs"
LOG_FILE="$LOG_DIR/application.log"
BACKUP_DIR="$LOG_DIR/backup"

# Cria a pasta de backup se não existir
mkdir -p $BACKUP_DIR

if [ -f "$LOG_FILE" ]; then
    TIMESTAMP=$(date +"%Y%m%d_%H%M%S")
    echo "📦 Compactando log atual: $TIMESTAMP"
    tar -czf "$BACKUP_DIR/log_$TIMESTAMP.tar.gz" "$LOG_FILE"
    
    echo "🧹 Limpando arquivo de log original..."
    > "$LOG_FILE"
    
    echo "✅ Pronto! O log foi resetado e o backup salvo em $BACKUP_DIR"
else
    echo "❌ Arquivo de log não encontrado. Rode o sistema primeiro!"
fi