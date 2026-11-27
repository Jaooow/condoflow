package persistencia;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import modelo.Reserva;

/** Reservas: leitura pela view vw_reserva; escrita pelas procedures sp_criar_reserva e sp_cancelar_reserva. */
public class ReservaDAO {

    private static final String COLUNAS =
            "SELECT id, area_id, area_nome, unidade_id, bloco_nome, unidade_numero, usuario_id, "
            + "usuario_nome, data_reserva, hora_inicio, hora_fim, status FROM vw_reserva ";

    // Reservas a partir de hoje (as mais antigas não interessam na tela); limite de 200 linhas.
    private static final String SQL_LISTAR = COLUNAS
            + "WHERE condominio_id = ? AND data_reserva >= TRUNC(SYSDATE) "
            + "ORDER BY data_reserva, hora_inicio FETCH FIRST 200 ROWS ONLY";
    private static final String SQL_LISTAR_DO_USUARIO = COLUNAS
            + "WHERE condominio_id = ? AND data_reserva >= TRUNC(SYSDATE) AND unidade_id IN "
            + "(SELECT unidade_id FROM vw_morador_unidade WHERE usuario_id = ?) "
            + "ORDER BY data_reserva, hora_inicio FETCH FIRST 200 ROWS ONLY";
    private static final String SQL_OCUPADAS = COLUNAS
            + "WHERE area_id = ? AND condominio_id = ? AND data_reserva = ? AND status = 'ATIVA' "
            + "ORDER BY hora_inicio";
    private static final String SQL_BUSCAR = COLUNAS + "WHERE id = ? AND condominio_id = ?";
    private static final String CALL_CRIAR = "{call sp_criar_reserva(?, ?, ?, ?, ?, ?, ?, ?)}";
    private static final String CALL_CANCELAR = "{call sp_cancelar_reserva(?, ?)}";

    public List<Reserva> listarFuturas(int condominioId) {
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_LISTAR)) {
            ps.setInt(1, condominioId);
            return ler(ps);
        } catch (SQLException e) {
            throw new DataAccessException("Erro ao listar as reservas.", e);
        }
    }

    /** Reservas das unidades em que o usuário mora. */
    public List<Reserva> listarFuturasDoUsuario(int condominioId, int usuarioId) {
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_LISTAR_DO_USUARIO)) {
            ps.setInt(1, condominioId);
            ps.setInt(2, usuarioId);
            return ler(ps);
        } catch (SQLException e) {
            throw new DataAccessException("Erro ao listar as reservas.", e);
        }
    }

    /** Reservas ativas da área no dia (para a página de disponibilidade). */
    public List<Reserva> listarOcupadas(int areaId, int condominioId, LocalDate data) {
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_OCUPADAS)) {
            ps.setInt(1, areaId);
            ps.setInt(2, condominioId);
            ps.setDate(3, Date.valueOf(data));
            return ler(ps);
        } catch (SQLException e) {
            throw new DataAccessException("Erro ao consultar a disponibilidade.", e);
        }
    }

    public Reserva buscarPorId(int id, int condominioId) {
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_BUSCAR)) {
            ps.setInt(1, id);
            ps.setInt(2, condominioId);
            List<Reserva> lista = ler(ps);
            return lista.isEmpty() ? null : lista.get(0);
        } catch (SQLException e) {
            throw new DataAccessException("Erro ao buscar a reserva.", e);
        }
    }

    /** Cria a reserva na transação recebida (conexão não é fechada aqui). Retorna o id gerado. */
    public int criar(Connection con, int areaId, int unidadeId, int usuarioId, int condominioId,
            LocalDate data, int horaInicio, int horaFim) {
        try (CallableStatement cs = con.prepareCall(CALL_CRIAR)) {
            cs.setInt(1, areaId);
            cs.setInt(2, unidadeId);
            cs.setInt(3, usuarioId);
            cs.setInt(4, condominioId);
            cs.setDate(5, Date.valueOf(data));
            cs.setInt(6, horaInicio);
            cs.setInt(7, horaFim);
            cs.registerOutParameter(8, Types.INTEGER);
            cs.execute();
            return cs.getInt(8);
        } catch (SQLException e) {
            throw BancoErros.traduzir("Erro ao criar a reserva.", e);
        }
    }

    public void cancelar(int id, int condominioId) {
        try (Connection con = ConnectionFactory.getConnection();
             CallableStatement cs = con.prepareCall(CALL_CANCELAR)) {
            cs.setInt(1, id);
            cs.setInt(2, condominioId);
            cs.execute();
        } catch (SQLException e) {
            throw BancoErros.traduzir("Erro ao cancelar a reserva.", e);
        }
    }

    private List<Reserva> ler(PreparedStatement ps) throws SQLException {
        try (ResultSet rs = ps.executeQuery()) {
            List<Reserva> lista = new ArrayList<>();
            while (rs.next()) {
                Reserva r = new Reserva();
                r.setId(rs.getInt("id"));
                r.setAreaId(rs.getInt("area_id"));
                r.setAreaNome(rs.getString("area_nome"));
                r.setUnidadeId(rs.getInt("unidade_id"));
                r.setBlocoNome(rs.getString("bloco_nome"));
                r.setUnidadeNumero(rs.getString("unidade_numero"));
                r.setUsuarioId(rs.getInt("usuario_id"));
                r.setUsuarioNome(rs.getString("usuario_nome"));
                r.setDataReserva(rs.getDate("data_reserva").toLocalDate());
                r.setHoraInicio(rs.getInt("hora_inicio"));
                r.setHoraFim(rs.getInt("hora_fim"));
                r.setStatus(rs.getString("status"));
                lista.add(r);
            }
            return lista;
        }
    }
}
