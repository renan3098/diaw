import { useEffect, useState } from 'react'
import { api } from '../api'
import { useAuth } from '../AuthContext'

const NOVO = { automovelId: '', dataInicio: '', dataFim: '' }
const dataBR = (iso) => iso.split('-').reverse().join('/')

export default function Pedidos() {
  const { isAgente } = useAuth()
  const [pedidos, setPedidos] = useState([])
  const [automoveis, setAutomoveis] = useState([])
  const [form, setForm] = useState(NOVO)
  const [editandoId, setEditandoId] = useState(null)
  const [erro, setErro] = useState('')

  const carregar = () => api.get('/pedidos').then(setPedidos).catch((e) => setErro(e.message))

  useEffect(() => {
    carregar()
    api.get('/automoveis').then(setAutomoveis)
  }, [])

  // Executa uma ação e recarrega a lista
  const executar = async (acao) => {
    setErro('')
    try {
      await acao()
      carregar()
    } catch (e) {
      setErro(e.message)
    }
  }

  const salvar = (e) => {
    e.preventDefault()
    executar(async () => {
      const dados = { ...form, automovelId: Number(form.automovelId) }
      if (editandoId) await api.put(`/pedidos/${editandoId}`, dados)
      else await api.post('/pedidos', dados)
      setForm(NOVO)
      setEditandoId(null)
    })
  }

  const editar = (p) => {
    setEditandoId(p.id)
    setForm({ automovelId: p.automovel.id, dataInicio: p.dataInicio, dataFim: p.dataFim })
  }

  const avaliar = (p, aprovado) => {
    const parecer = window.prompt(aprovado ? 'Parecer (aprovação):' : 'Motivo da reprovação:')
    if (parecer === null) return
    executar(() => api.post(`/pedidos/${p.id}/avaliar`, { aprovado, parecer }))
  }

  const mostrarForm = !isAgente || editandoId

  return (
    <section>
      <h2>{isAgente ? 'Pedidos para avaliar' : 'Meus pedidos'}</h2>

      {mostrarForm && (
        <form className="cartao linha" onSubmit={salvar}>
          <select required value={form.automovelId} onChange={(e) => setForm({ ...form, automovelId: e.target.value })}>
            <option value="">Escolha o automóvel</option>
            {automoveis.map((a) => (
              <option key={a.id} value={a.id}>{a.marca} {a.modelo} ({a.placa})</option>
            ))}
          </select>
          <input type="date" required value={form.dataInicio} onChange={(e) => setForm({ ...form, dataInicio: e.target.value })} />
          <input type="date" required value={form.dataFim} onChange={(e) => setForm({ ...form, dataFim: e.target.value })} />
          <button type="submit">{editandoId ? 'Salvar alteração' : 'Criar pedido'}</button>
          {editandoId && (
            <button type="button" className="secundario" onClick={() => { setEditandoId(null); setForm(NOVO) }}>Voltar</button>
          )}
        </form>
      )}

      {erro && <p className="erro">{erro}</p>}

      <table>
        <thead>
          <tr>
            <th>#</th>
            {isAgente && <th>Cliente</th>}
            <th>Automóvel</th>
            <th>Período</th>
            <th>Status</th>
            <th>Parecer / Contrato</th>
            <th></th>
          </tr>
        </thead>
        <tbody>
          {pedidos.map((p) => (
            <tr key={p.id}>
              <td>{p.id}</td>
              {isAgente && <td>{p.cliente.nome}</td>}
              <td>{p.automovel.marca} {p.automovel.modelo}</td>
              <td>{dataBR(p.dataInicio)} a {dataBR(p.dataFim)}</td>
              <td><span className={`status ${p.status}`}>{p.status}</span></td>
              <td>
                {p.parecer}
                {p.contrato && (
                  <small><br />Contrato nº {p.contrato.id}{p.contrato.credito && ` · crédito: ${p.contrato.banco.nome}`}</small>
                )}
              </td>
              <td className="acoes">
                {p.status === 'PENDENTE' && (
                  <>
                    <button className="secundario" onClick={() => editar(p)}>Modificar</button>
                    {isAgente ? (
                      <>
                        <button onClick={() => avaliar(p, true)}>Aprovar</button>
                        <button className="perigo" onClick={() => avaliar(p, false)}>Reprovar</button>
                      </>
                    ) : (
                      <button className="perigo" onClick={() => executar(() => api.post(`/pedidos/${p.id}/cancelar`))}>
                        Cancelar
                      </button>
                    )}
                  </>
                )}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
      {pedidos.length === 0 && <p>Nenhum pedido ainda.</p>}
    </section>
  )
}
