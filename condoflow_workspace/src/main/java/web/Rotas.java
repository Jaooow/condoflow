package web;

import java.util.Map;

/** Cada módulo registra suas próprias rotas implementando esta interface. */
public interface Rotas {
	
	void registrar(Map<String, Command> rotas);
	
}
