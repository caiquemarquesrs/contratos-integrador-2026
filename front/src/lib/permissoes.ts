import { sessaoAtual } from "@/plataforma/sessao";
import { API_MODE } from "@/services";

/**
 * Permissões do usuário logado, lidas do claim "perms" do token da sessão (Contrato §5).
 * Só esconde controles: quem decide é a API, que responde 403 a quem não tem a permissão.
 * No modo mock não há token, então tudo fica liberado para a demonstração.
 */
function permissoesDoToken(): string[] {
  const token = sessaoAtual()?.token;
  if (!token) return [];
  try {
    let base64 = token.split(".")[1].replace(/-/g, "+").replace(/_/g, "/");
    while (base64.length % 4) base64 += "=";
    const payload = JSON.parse(atob(base64));
    return Array.isArray(payload.perms) ? payload.perms : [];
  } catch {
    return [];
  }
}

export function temPermissao(codigo: string): boolean {
  if (API_MODE === "mock") return true;
  return permissoesDoToken().includes(codigo);
}
