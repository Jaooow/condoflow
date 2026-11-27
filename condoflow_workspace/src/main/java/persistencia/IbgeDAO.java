package persistencia;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import modelo.Localidade;

/** Consultas à base geográfica do IBGE (views vw_regiao, vw_uf e vw_municipio). */
public class IbgeDAO {

    private static final String SQL_REGIOES = "SELECT id, nome, sigla FROM vw_regiao ORDER BY nome";
    private static final String SQL_UFS =
            "SELECT id, nome, sigla FROM vw_uf WHERE id_regiao = ? ORDER BY nome";
    private static final String SQL_MUNICIPIOS =
            "SELECT id, nome, NULL AS sigla FROM vw_municipio WHERE id_uf = ? ORDER BY nome";

    public List<Localidade> regioes() {
        return listar(SQL_REGIOES, 0, "Erro ao listar as regiões.");
    }

    public List<Localidade> ufsDaRegiao(int regiaoId) {
        return listar(SQL_UFS, regiaoId, "Erro ao listar as UFs.");
    }

    public List<Localidade> municipiosDaUf(int ufId) {
        return listar(SQL_MUNICIPIOS, ufId, "Erro ao listar os municípios.");
    }

    private List<Localidade> listar(String sql, int parametro, String erro) {
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (sql.contains("?")) {
                ps.setInt(1, parametro);
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<Localidade> lista = new ArrayList<>();
                while (rs.next()) {
                    lista.add(new Localidade(rs.getInt("id"), rs.getString("nome"), rs.getString("sigla")));
                }
                return lista;
            }
        } catch (SQLException e) {
            throw new DataAccessException(erro, e);
        }
    }
}
