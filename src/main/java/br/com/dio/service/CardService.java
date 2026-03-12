package br.com.dio.service;

import br.com.dio.dto.BoardColumnInfoDTO;
import br.com.dio.exception.CardBlockedException;
import br.com.dio.exception.CardFinishedException;
import br.com.dio.exception.EntityNotFoundException;
import br.com.dio.persistence.dao.BlockDAO;
import br.com.dio.persistence.dao.CardDAO;
import br.com.dio.persistence.entity.CardEntity;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import static br.com.dio.persistence.entity.BoardColumnKindEnum.CANCEL;
import static br.com.dio.persistence.entity.BoardColumnKindEnum.FINAL;

@AllArgsConstructor
@Slf4j
public class CardService {

    private final Connection connection;

    public CardEntity create(final CardEntity entity) throws SQLException {
        try {
            log.info("Iniciando criação de card: {}", entity.getTitle());
            var originalTitle = entity.getTitle();
            var formattedTitle = originalTitle.trim().toUpperCase();

            if (formattedTitle.isEmpty())
                throw new IllegalArgumentException("Título vazio!");
            if (formattedTitle.length() > 255)
                throw new IllegalArgumentException("Título muito longo!");

            entity.setTitle(formattedTitle);
            if (!originalTitle.equals(formattedTitle)) {
                log.info("Título padronizado para: {}", formattedTitle);
            }

            new CardDAO(connection).insert(entity);
            connection.commit();
            log.info("Card criado com sucesso. ID: {}", entity.getId());
            return entity;
        } catch (Exception ex) {
            log.error("Erro ao criar card: {}", ex.getMessage());
            connection.rollback();
            throw ex;
        }
    }

    public void moveToNextColumn(final Long cardId, final List<BoardColumnInfoDTO> boardColumnsInfo)
            throws SQLException {
        try {
            log.info("Solicitação para mover card ID: {} para próxima coluna", cardId);
            var dao = new CardDAO(connection);
            var dto = dao.findById(cardId).orElseThrow(() -> new EntityNotFoundException("Card não encontrado"));

            if (dto.blocked()) {
                log.warn("Tentativa de mover card bloqueado ID: {}", cardId);
                throw new CardBlockedException("Card %s bloqueado!".formatted(cardId));
            }

            var currentColumn = boardColumnsInfo.stream()
                    .filter(bc -> bc.id().equals(dto.columnId()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException("Card pertence a outro board"));

            if (currentColumn.kind().equals(FINAL))
                throw new CardFinishedException("Card já finalizado");

            var nextColumn = boardColumnsInfo.stream()
                    .filter(bc -> bc.order() == currentColumn.order() + 1)
                    .findFirst().orElseThrow(() -> new IllegalStateException("Próxima coluna não encontrada"));

            dao.moveToColumn(nextColumn.id(), cardId);
            connection.commit();
            log.info("Card {} movido com sucesso para a coluna: {}", cardId, nextColumn.name());
        } catch (Exception ex) {
            log.error("Erro ao mover card {}: {}", cardId, ex.getMessage());
            connection.rollback();
            throw ex;
        }
    }

    public void cancel(final Long cardId, final Long cancelColumnId, final List<BoardColumnInfoDTO> boardColumnsInfo)
            throws SQLException {
        try {
            log.info("Solicitação para CANCELAR card ID: {}", cardId);
            var dao = new CardDAO(connection);
            var dto = dao.findById(cardId).orElseThrow(() -> new EntityNotFoundException("Card não encontrado"));

            if (dto.blocked()) {
                log.warn("Bloqueio impede cancelamento do card ID: {}", cardId);
                throw new CardBlockedException("Card bloqueado!");
            }

            dao.moveToColumn(cancelColumnId, cardId);
            connection.commit();
            log.info("Card {} cancelado com sucesso.", cardId);
        } catch (Exception ex) {
            log.error("Erro ao cancelar card {}: {}", cardId, ex.getMessage());
            connection.rollback();
            throw ex;
        }
    }

    public void block(final Long id, final String reason, final List<BoardColumnInfoDTO> boardColumnsInfo)
            throws SQLException {
        try {
            log.info("Bloqueando card ID: {}. Motivo: {}", id, reason);
            var dao = new CardDAO(connection);
            var dto = dao.findById(id).orElseThrow(() -> new EntityNotFoundException("Card não encontrado"));

            if (dto.blocked())
                throw new CardBlockedException("Card já está bloqueado");

            new BlockDAO(connection).block(reason, id);
            connection.commit();
            log.info("Card {} bloqueado com sucesso.", id);
        } catch (Exception ex) {
            log.error("Erro ao bloquear card {}: {}", id, ex.getMessage());
            connection.rollback();
            throw ex;
        }
    }

    public void unblock(final Long id, final String reason) throws SQLException {
        try {
            log.info("Desbloqueando card ID: {}. Motivo: {}", id, reason);
            var dao = new CardDAO(connection);
            var dto = dao.findById(id).orElseThrow(() -> new EntityNotFoundException("Card não encontrado"));

            if (!dto.blocked())
                throw new CardBlockedException("Card não está bloqueado");

            new BlockDAO(connection).unblock(reason, id);
            connection.commit();
            log.info("Card {} desbloqueado com sucesso.", id);
        } catch (Exception ex) {
            log.error("Erro ao desbloquear card {}: {}", id, ex.getMessage());
            connection.rollback();
            throw ex;
        }
    }
}