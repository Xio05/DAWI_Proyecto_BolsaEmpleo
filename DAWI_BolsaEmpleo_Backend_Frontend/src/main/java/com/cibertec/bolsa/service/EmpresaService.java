package com.cibertec.bolsa.service;

import com.cibertec.bolsa.dto.DashboardEmpresaDTO;

public interface EmpresaService {
    public DashboardEmpresaDTO obtenerDashboard(Integer idUsuario);
}
