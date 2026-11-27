package persistencia;

import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import dto.DashboardDTO;

/** Consultas do painel financeiro: views vw_resumo_condominio e vw_condominio_geografia e a MV mv_inadimplencia_uf. */
public class DashboardDAO {

    private static final String SQL_RESUMO =
            "SELECT total_emitido, total_recebido, total_em_aberto, total_vencido, total_vencido_original, "
            + "qtde_vencidas, unidades_inadimplentes FROM vw_resumo_condominio WHERE condominio_id = ?";
    private static final String SQL_GEOGRAFIA =
            "SELECT nome, municipio, sigla_uf, id_uf, id_regiao, regiao_nome "
            + "FROM vw_condominio_geografia WHERE id = ?";
    private static final String SQL_MEDIA_UF =
            "SELECT pct_inadimplencia FROM mv_inadimplencia_uf WHERE id_uf = ?";
    private static final String SQL_MEDIA_REGIAO =
            "SELECT NVL(ROUND(100 * SUM(total_vencido) / NULLIF(SUM(total_emitido), 0), 2), 0) "
            + "FROM mv_inadimplencia_uf WHERE id_regiao = ?";
    private static final String SQL_RANKING =
            "SELECT sigla_uf, uf_nome, qtde_condominios, pct_inadimplencia FROM mv_inadimplencia_uf "
            + "WHERE qtde_condominios > 0 ORDER BY pct_inadimplencia DESC FETCH FIRST 5 ROWS ONLY";
    private static final String CALL_ATUALIZAR = "{call sp_atualizar_painel}";

    /** Monta o DTO do painel; retorna null se o condomínio não existir. */
    public DashboardDTO montar(int condominioId) {
        try (Connection con = ConnectionFactory.getConnection()) {
            DashboardDTO dto = new DashboardDTO();
            int ufId;
            int regiaoId;

            try (PreparedStatement ps = con.prepareStatement(SQL_GEOGRAFIA)) {
                ps.setInt(1, condominioId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        return null;
                    }
                    dto.setCondominioNome(rs.getString("nome"));
                    dto.setMunicipio(rs.getString("municipio"));
                    dto.setUfSigla(rs.getString("sigla_uf"));
                    dto.setRegiaoNome(rs.getString("regiao_nome"));
                    ufId = rs.getInt("id_uf");
                    regiaoId = rs.getInt("id_regiao");
                }
            }

            try (PreparedStatement ps = con.prepareStatement(SQL_RESUMO)) {
                ps.setInt(1, condominioId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        BigDecimal emitido = rs.getBigDecimal("total_emitido");
                        BigDecimal vencidoOriginal = rs.getBigDecimal("total_vencido_original");
                        dto.setTotalEmitido(emitido);
                        dto.setTotalRecebido(rs.getBigDecimal("total_recebido"));
                        dto.setTotalEmAberto(rs.getBigDecimal("total_em_aberto"));
                        dto.setTotalVencido(rs.getBigDecimal("total_vencido"));
                        dto.setQtdeVencidas(rs.getInt("qtde_vencidas"));
                        dto.setUnidadesInadimplentes(rs.getInt("unidades_inadimplentes"));
                        if (emitido.signum() > 0) {
                            dto.setPercInadimplencia(vencidoOriginal.multiply(BigDecimal.valueOf(100))
                                    .divide(emitido, 2, java.math.RoundingMode.HALF_UP));
                        }
                    }
                }
            }

            dto.setPercMediaUf(percentual(con, SQL_MEDIA_UF, ufId));
            dto.setPercMediaRegiao(percentual(con, SQL_MEDIA_REGIAO, regiaoId));

            List<DashboardDTO.LinhaUf> ranking = new ArrayList<>();
            try (PreparedStatement ps = con.prepareStatement(SQL_RANKING);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ranking.add(new DashboardDTO.LinhaUf(rs.getString("sigla_uf"), rs.getString("uf_nome"),
                            rs.getInt("qtde_condominios"), rs.getBigDecimal("pct_inadimplencia")));
                }
            }
            dto.setRanking(ranking);
            return dto;
        } catch (SQLException e) {
            throw new DataAccessException("Erro ao montar o painel financeiro.", e);
        }
    }

    /** Atualiza a view materializada (procedure sp_atualizar_painel). */
    public void atualizarPainel() {
        try (Connection con = ConnectionFactory.getConnection();
             CallableStatement cs = con.prepareCall(CALL_ATUALIZAR)) {
            cs.execute();
        } catch (SQLException e) {
            throw BancoErros.traduzir("Erro ao atualizar o painel.", e);
        }
    }

    private BigDecimal percentual(Connection con, String sql, int id) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getBigDecimal(1) != null ? rs.getBigDecimal(1) : BigDecimal.ZERO;
            }
        }
    }
}
