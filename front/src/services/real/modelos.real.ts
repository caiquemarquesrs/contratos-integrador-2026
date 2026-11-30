import type { ModelosService } from "@/services/contracts";
import { http, listarTodasAsPaginas } from "@/services/real/http";
import type { ModeloContrato } from "@/types/contratos";

interface ApiModelo {
  id: string;
  nome: string;
  descricao: string | null;
  conteudo?: string | null;
  criadoEm?: string | null;
}

function paraModelo(m: ApiModelo): ModeloContrato {
  return {
    id: m.id,
    nome: m.nome,
    descricao: m.descricao ?? undefined,
    conteudo: m.conteudo ?? undefined,
    criadoEm: m.criadoEm ?? undefined,
  };
}

export const modelosReal: ModelosService = {
  async listar() {
    const templates = await listarTodasAsPaginas<ApiModelo>("/contratos/modelos");
    return templates.map(paraModelo);
  },
  async criar(input) {
    const modelo = await http.post<ApiModelo>("/contratos/modelos", {
      nome: input.nome.trim(),
      descricao: input.descricao?.trim() || null,
      conteudo: input.conteudo,
    });
    return paraModelo(modelo);
  },
};
