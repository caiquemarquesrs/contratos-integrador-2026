import { useEffect, useState } from "react";
import { Download, Eye } from "lucide-react";
import { Button, PageHeader, Pagination } from "@/components/ui";
import { documentos } from "@/services";
import { formatDate, formatBytes } from "@/lib/format";
import { navegar } from "@/plataforma/rotas";
import { getErrorMessage, type Documento } from "@/types/contratos";

const PAGE_SIZE = 10;

/** Documentos de todos os contratos (menu Documentos). Cada documento abre o contrato de origem. */
export function DocumentosPage() {
  const [items, setItems] = useState<Documento[]>([]);
  const [total, setTotal] = useState(0);
  const [page, setPage] = useState(1);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [baixando, setBaixando] = useState<string | null>(null);
  const [visualizando, setVisualizando] = useState<string | null>(null);

  useEffect(() => {
    let active = true;
    setLoading(true);
    setError("");
    documentos
      .listarTodos(page, PAGE_SIZE)
      .then((r) => {
        if (!active) return;
        setItems(r.items);
        setTotal(r.total);
      })
      .catch((e: unknown) => {
        if (active) setError(getErrorMessage(e, "Não foi possível carregar os documentos."));
      })
      .finally(() => {
        if (active) setLoading(false);
      });
    return () => {
      active = false;
    };
  }, [page]);

  const baixar = async (id: string) => {
    setBaixando(id);
    setError("");
    try {
      await documentos.baixar(id);
    } catch (e) {
      setError(getErrorMessage(e, "Não foi possível baixar o documento."));
    } finally {
      setBaixando(null);
    }
  };

  const visualizar = async (id: string) => {
    setVisualizando(id);
    setError("");
    try {
      await documentos.visualizar(id);
    } catch (e) {
      setError(getErrorMessage(e, "Não foi possível abrir o documento."));
    } finally {
      setVisualizando(null);
    }
  };

  return (
    <div className="mx-auto max-w-6xl space-y-4 p-4 md:p-6">
      <PageHeader title="Documentos" description="Arquivos de todos os contratos. Clique no contrato para abri-lo." />

      {error && <div role="alert" className="rounded-lg bg-red-50 p-3 text-sm text-red-700">{error}</div>}

      <div className="overflow-hidden rounded-xl border border-borda bg-superficie">
        {loading ? (
          <p className="p-6 text-sm text-texto-3">Carregando documentos...</p>
        ) : items.length === 0 ? (
          <p className="p-6 text-sm text-texto-3">Nenhum documento enviado ainda.</p>
        ) : (
          <table className="w-full text-sm">
            <thead className="bg-superficie-2 text-left text-xs uppercase tracking-wide text-texto-2">
              <tr>
                <th className="px-4 py-3">Documento</th>
                <th className="px-4 py-3">Contrato</th>
                <th className="px-4 py-3">Tamanho</th>
                <th className="px-4 py-3">Enviado em</th>
                <th className="px-4 py-3 text-right">Ações</th>
              </tr>
            </thead>
            <tbody>
              {items.map((d) => (
                <tr key={d.id} className="border-t border-borda">
                  <td className="px-4 py-3 font-medium text-titulo">{d.nome}</td>
                  <td className="px-4 py-3">
                    <button
                      type="button"
                      onClick={() => navegar(`/contratos/${encodeURIComponent(d.contratoId)}`)}
                      className="font-semibold text-brand-700 hover:underline"
                    >
                      {d.contratoNumero ?? "Ver contrato"}
                    </button>
                  </td>
                  <td className="px-4 py-3 text-texto-2">{d.arquivoTamanho ? formatBytes(d.arquivoTamanho) : "—"}</td>
                  <td className="px-4 py-3 text-texto-2">{formatDate(d.enviadoEm)}</td>
                  <td className="px-4 py-3 text-right">
                    <div className="flex justify-end gap-2">
                      <Button
                        variant="outline"
                        size="sm"
                        onClick={() => visualizar(d.id)}
                        loading={visualizando === d.id}
                        aria-label={`Visualizar documento ${d.nome}`}
                      >
                        <Eye className="mr-1 h-3 w-3" /> Visualizar documento
                      </Button>
                      <Button
                        variant="outline"
                        size="sm"
                        onClick={() => baixar(d.id)}
                        loading={baixando === d.id}
                        aria-label={`Baixar ${d.nome}`}
                      >
                        <Download className="mr-1 h-3 w-3" /> Baixar
                      </Button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>

      {total > PAGE_SIZE && (
        <Pagination page={page} pageSize={PAGE_SIZE} total={total} onPageChange={setPage} />
      )}
    </div>
  );
}
