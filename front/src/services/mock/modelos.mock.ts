import type { ModelosService } from "@/services/contracts";
import { db } from "@/services/mock/db";
import { delay } from "@/services/mock/helpers";

export const modelosMock: ModelosService = {
  async listar() {
    return delay(db().modelos);
  },
  async criar(input) {
    const modelo = { id: crypto.randomUUID(), nome: input.nome, descricao: input.descricao, conteudo: input.conteudo, criadoEm: new Date().toISOString() };
    db().modelos.push(modelo);
    return delay(modelo);
  },
};
