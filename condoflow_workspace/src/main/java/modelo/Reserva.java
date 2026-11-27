package modelo;

import java.time.LocalDate;

import util.Formato;

public class Reserva {

    private int id;
    private int areaId;
    private String areaNome;
    private int unidadeId;
    private String blocoNome;
    private String unidadeNumero;
    private int usuarioId;
    private String usuarioNome;
    private LocalDate dataReserva;
    private int horaInicio;
    private int horaFim;
    private String status; // ATIVA, CANCELADA

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getAreaId() { return areaId; }
    public void setAreaId(int areaId) { this.areaId = areaId; }
    public String getAreaNome() { return areaNome; }
    public void setAreaNome(String areaNome) { this.areaNome = areaNome; }
    public int getUnidadeId() { return unidadeId; }
    public void setUnidadeId(int unidadeId) { this.unidadeId = unidadeId; }
    public String getBlocoNome() { return blocoNome; }
    public void setBlocoNome(String blocoNome) { this.blocoNome = blocoNome; }
    public String getUnidadeNumero() { return unidadeNumero; }
    public void setUnidadeNumero(String unidadeNumero) { this.unidadeNumero = unidadeNumero; }
    public int getUsuarioId() { return usuarioId; }
    public void setUsuarioId(int usuarioId) { this.usuarioId = usuarioId; }
    public String getUsuarioNome() { return usuarioNome; }
    public void setUsuarioNome(String usuarioNome) { this.usuarioNome = usuarioNome; }
    public LocalDate getDataReserva() { return dataReserva; }
    public void setDataReserva(LocalDate dataReserva) { this.dataReserva = dataReserva; }
    public int getHoraInicio() { return horaInicio; }
    public void setHoraInicio(int horaInicio) { this.horaInicio = horaInicio; }
    public int getHoraFim() { return horaFim; }
    public void setHoraFim(int horaFim) { this.horaFim = horaFim; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getDataFmt() { return Formato.data(dataReserva); }
}
