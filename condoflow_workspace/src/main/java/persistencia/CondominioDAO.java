package persistencia;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import modelo.Condominio;

/** Acesso ao condomínio: leitura pela view vw_condominio_geografia (já com os dados do IBGE). */
public class CondominioDAO {

    private static final String SQL_BUSCAR =
            "SELECT id, nome, cnpj, endereco, id_municipio, municipio, id_uf, sigla_uf, "
            + "id_regiao, regiao_nome FROM vw_condominio_geografia WHERE id = ?";
    private static final String CALL_ATUALIZAR = "{call sp_condominio_atualizar(?, ?, ?, ?, ?)}";

    public Condominio buscarPorId(int id) {
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(SQL_BUSCAR)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Condominio c = new Condominio();
                c.setId(rs.getInt("id"));
                c.setNome(rs.getString("nome"));
                c.setCnpj(rs.getString("cnpj"));
                c.setEndereco(rs.getString("endereco"));
                c.setMunicipioId(rs.getInt("id_municipio"));
                c.setMunicipioNome(rs.getString("municipio"));
                c.setUfId(rs.getInt("id_uf"));
                c.setUfSigla(rs.getString("sigla_uf"));
                c.setRegiaoId(rs.getInt("id_regiao"));
                c.setRegiaoNome(rs.getString("regiao_nome"));
                return c;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Erro ao buscar o condomínio.", e);
        }
    }

    public void atualizar(Condominio c) {
        try (Connection con = ConnectionFactory.getConnection();
             CallableStatement cs = con.prepareCall(CALL_ATUALIZAR)) {

            cs.setInt(1, c.getId());
            cs.setString(2, c.getNome());
            cs.setString(3, c.getCnpj());      // pode ser nulo (campo opcional)
            cs.setString(4, c.getEndereco());
            cs.setInt(5, c.getMunicipioId());
            cs.execute();
        } catch (SQLException e) {
            throw BancoErros.traduzir("Erro ao atualizar o condomínio.", e);
        }
    }
}
