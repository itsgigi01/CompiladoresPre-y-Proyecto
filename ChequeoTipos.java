public class ChequeoTipos {
    private TablaSimbolos ts = new TablaSimbolos();

    public String chequear(Nodo nodo) {
        if (nodo == null) return "void";

        switch (nodo.nombre) {
            case "Programa":
            case "Bloque":
            case "Declaraciones":
            case "Sentencias":
                for (Nodo h : nodo.hijos) chequear(h);
                return "void";

            case "Declaracion": {
                String tipo = nodo.hijos.get(0).valor;     // hijo[0] = Tipo ("int"/"bool")
                String nombreVar = nodo.hijos.get(1).valor; // hijo[1] = Identificador
                ts.declarar(nombreVar, tipo, nodo.linea);

                // CRÍTICO: Si hay inicialización (3 hijos), verificar compatibilidad de tipos
                if (nodo.hijos.size() > 2) {
                    String tipoExpr = chequear(nodo.hijos.get(2));
                    if (!tipo.equals(tipoExpr)) {
                        throw new RuntimeException("Error de tipos en línea " + (nodo.linea+1) +
                                ": no se puede inicializar variable de tipo " + tipo + " con expresión de tipo " + tipoExpr);
                    }
                }
                return tipo;
            }

            case "Asignacion": {
                String nombreVar = nodo.hijos.get(0).valor;
                String tipoVar = ts.obtenerTipo(nombreVar, nodo.linea);
                String tipoExpr = chequear(nodo.hijos.get(1));
                if (!tipoVar.equals(tipoExpr)) {
                    throw new RuntimeException("Error de tipos en línea " + (nodo.linea+1) +
                            ": no se puede asignar " + tipoExpr + " a " + tipoVar);
                }
                return tipoVar;
            }

            case "Return":
                return nodo.hijos.isEmpty() ? "void" : chequear(nodo.hijos.get(0));

            case "Identificador":
                return ts.obtenerTipo(nodo.valor, nodo.linea);

            case "Numero":
                return "int";

            case "Bool":
            case "True":
            case "False":
                return "bool";

            case "Suma": {
                String t1 = chequear(nodo.hijos.get(0));
                String t2 = chequear(nodo.hijos.get(1));
                if (!(t1.equals("int") && t2.equals("int"))) {
                    throw new RuntimeException("Error de tipos en suma (línea " + (nodo.linea+1) + "): se esperaban operandos int, pero se encontraron " + t1 + " y " + t2);
                }
                return "int";
            }

            case "Resta": {
                String t1 = chequear(nodo.hijos.get(0));
                String t2 = chequear(nodo.hijos.get(1));
                if (!(t1.equals("int") && t2.equals("int"))) {
                    throw new RuntimeException("Error de tipos en resta (línea " + (nodo.linea+1) + "): se esperaban operandos int");
                }
                return "int";
            }

            case "Multiplicacion": {
                String t1 = chequear(nodo.hijos.get(0));
                String t2 = chequear(nodo.hijos.get(1));
                if (!(t1.equals("int") && t2.equals("int"))) {
                    throw new RuntimeException("Error de tipos en multiplicación (línea " + (nodo.linea+1) + "): se esperaban operandos int");
                }
                return "int";
            }

            case "Division": {
                String t1 = chequear(nodo.hijos.get(0));
                String t2 = chequear(nodo.hijos.get(1));
                if (!(t1.equals("int") && t2.equals("int"))) {
                    throw new RuntimeException("Error de tipos en división (línea " + (nodo.linea+1) + "): se esperaban operandos int");
                }
                return "int";
            }

            case "Modulo": {
                String t1 = chequear(nodo.hijos.get(0));
                String t2 = chequear(nodo.hijos.get(1));
                if (!(t1.equals("int") && t2.equals("int"))) {
                    throw new RuntimeException("Error de tipos en módulo (línea " + (nodo.linea+1) + "): se esperaban operandos int");
                }
                return "int";
            }

            case "Menor":
            case "Mayor": {
                String t1 = chequear(nodo.hijos.get(0));
                String t2 = chequear(nodo.hijos.get(1));
                if (!(t1.equals("int") && t2.equals("int"))) {
                    throw new RuntimeException("Error de tipos en comparación (línea " + (nodo.linea+1) + "): se esperaban operandos int");
                }
                return "bool";
            }

            case "Igual": {
                String t1 = chequear(nodo.hijos.get(0));
                String t2 = chequear(nodo.hijos.get(1));
                if (!t1.equals(t2)) {
                    throw new RuntimeException("Error de tipos en igualdad (línea " + (nodo.linea+1) + "): tipos incompatibles " + t1 + " y " + t2);
                }
                return "bool";
            }

            case "And":
            case "Or": {
                String t1 = chequear(nodo.hijos.get(0));
                String t2 = chequear(nodo.hijos.get(1));
                if (!(t1.equals("bool") && t2.equals("bool"))) {
                    throw new RuntimeException("Error de tipos en operador lógico (línea " + (nodo.linea+1) + "): se esperaban operandos bool");
                }
                return "bool";
            }

            case "Not": {
                String t = chequear(nodo.hijos.get(0));
                if (!t.equals("bool")) {
                    throw new RuntimeException("Error de tipos en NOT (línea " + (nodo.linea+1) + "): se esperaba operando bool");
                }
                return "bool";
            }

            case "MenosUnario":
            case "Uminus": {
                String t = chequear(nodo.hijos.get(0));
                if (!t.equals("int")) {
                    throw new RuntimeException("Error de tipos en menos unario (línea " + (nodo.linea+1) + "): se esperaba operando int");
                }
                return "int";
            }

            case "If":
            case "While": {
                String tipoCond = chequear(nodo.hijos.get(0));
                if (!tipoCond.equals("bool")) {
                    throw new RuntimeException("Error de tipos en condición (línea " + (nodo.linea+1) + "): se esperaba tipo bool, pero se encontró " + tipoCond);
                }
                // Chequear cuerpo
                for (int i = 1; i < nodo.hijos.size(); i++) {
                    chequear(nodo.hijos.get(i));
                }
                return "void";
            }

            default:
                for (Nodo h : nodo.hijos) chequear(h);
                return "void";
        }
    }
}