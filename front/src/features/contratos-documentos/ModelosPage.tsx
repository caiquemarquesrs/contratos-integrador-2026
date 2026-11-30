import { useEffect, useState } from "react";
import { Plus } from "lucide-react";
import {
  Button,
  FormField,
  Input,
  Modal,
  PageHeader,
  Textarea,
} from "@/components/ui";
import { modelos } from "@/services";
import { formatDate } from "@/lib/format";
import { getErrorMessage, type ModeloContrato } from "@/types/contratos";
import { temPermissao } from "@/lib/permissoes";

/** Modelos de contrato (RF-03): listagem, visualização do conteúdo e cadastro. */
export function ModelosPage() {
  const [items, setItems] = useState<ModeloContrato[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [selecionado, setSelecionado] = useState<ModeloContrato | null>(null);
  const [criando, setCriando] = useState(false);
  const [nome, setNome] = useState("");
  const [descricao, setDescricao] = useState("");
  const [conteudo, setConteudo] = useState("");
  const [formError, setFormError] = useState("");
  const [salvando, setSalvando] = useState(false);

  const carregar = async () => {
    setLoading(true);
    setError("");
    try {
      setItems(await modelos.listar());
    } catch (e) {
      setError(getErrorMessage(e, "Não foi possível carregar os modelos."));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    void carregar();
  }, []);

  const abrirCadastro = () => {
    setNome("");
    setDescricao("");
    setConteudo("");
    setFormError("");
    setCriando(true);
  };

  const salvar = async () => {
    if (!nome.trim()) return setFormError("Informe o nome do modelo.");
    if (!conteudo.trim()) return setFormError("Informe o conteúdo do modelo.");
    setSalvando(true);
    setFormError("");
    try {
      const novo = await modelos.criar({ nome: nome.trim(), descricao: descricao.trim() || undefined, conteudo });
      setItems((atual) => [...atual, novo].sort((a, b) => a.nome.localeCompare(b.nome)));
      setCriando(false);
    } catch (e) {
      setFormError(getErrorMessage(e, "Não foi possível cadastrar o modelo."));
    } finally {
      setSalvando(false);
    }
  };

  return (
    <div className="mx-auto max-w-6xl space-y-4 p-4 md:p-6">
      <PageHeader title="Modelos de Contrato" description="Modelos usados como base ao cadastrar contratos.">
        {temPermissao("contratos.modelo.administrar") && (
          <Button onClick={abrirCadastro}>
            <Plus className="mr-1.5 h-4 w-4" /> Novo modelo
          </Button>
        )}
      </PageHeader>

      {error && <div role="alert" className="rounded-lg bg-red-50 p-3 text-sm text-red-700">{error}</div>}

      <div className="overflow-hidden rounded-xl border border-borda bg-superficie">
        {loading ? (
          <p className="p-6 text-sm text-texto-2">Carregando modelos...</p>
        ) : items.length === 0 ? (
          <p className="p-6 text-sm text-texto-2">Nenhum modelo cadastrado.</p>
        ) : (
          <table className="w-full text-sm">
            <thead className="bg-superficie-2 text-left text-xs uppercase tracking-wide text-texto-2">
              <tr>
                <th className="px-4 py-3">Nome</th>
                <th className="px-4 py-3">Descrição</th>
                <th className="px-4 py-3">Criado em</th>
              </tr>
            </thead>
            <tbody>
              {items.map((m) => (
                <tr
                  key={m.id}
                  onClick={() => setSelecionado(m)}
                  className="cursor-pointer border-t border-borda hover:bg-superficie-2"
                >
                  <td className="px-4 py-3 font-medium text-titulo">{m.nome}</td>
                  <td className="px-4 py-3 text-texto-2">{m.descricao || "—"}</td>
                  <td className="px-4 py-3 text-texto-2">{formatDate(m.criadoEm)}</td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>

      <Modal
        open={selecionado !== null}
        onClose={() => setSelecionado(null)}
        title={selecionado?.nome ?? ""}
        subtitle={selecionado?.descricao}
        size="lg"
      >
        <pre className="whitespace-pre-wrap rounded-lg bg-superficie-2 p-4 text-sm text-texto">
          {selecionado?.conteudo || "Este modelo não tem conteúdo."}
        </pre>
      </Modal>

      <Modal
        open={criando}
        onClose={() => setCriando(false)}
        title="Novo modelo de contrato"
        size="lg"
        footer={
          <>
            <Button variant="outline" onClick={() => setCriando(false)} disabled={salvando}>Cancelar</Button>
            <Button onClick={salvar} loading={salvando}>Salvar modelo</Button>
          </>
        }
      >
        <div className="space-y-4">
          {formError && <div role="alert" className="rounded-lg bg-red-50 p-3 text-sm text-red-700">{formError}</div>}
          <FormField label="Nome" required>
            <Input value={nome} onChange={(e) => setNome(e.target.value)} maxLength={255} />
          </FormField>
          <FormField label="Descrição">
            <Input value={descricao} onChange={(e) => setDescricao(e.target.value)} maxLength={500} />
          </FormField>
          <FormField label="Conteúdo" required>
            <Textarea rows={10} value={conteudo} onChange={(e) => setConteudo(e.target.value)} />
          </FormField>
        </div>
      </Modal>
    </div>
  );
}
