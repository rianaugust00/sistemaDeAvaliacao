import { useEffect, useEffectEvent } from 'react'
import { useForm, useWatch } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { z } from 'zod'
import { classeCampo } from './estilos'

// Esquema Zod: descreve as regras do formulário num só lugar.
// O e-mail é opcional: vazio é aceito; preenchido precisa ser um e-mail válido.
const esquema = z.object({
  consentimento: z.boolean(),
  nome: z.string().trim().max(120, 'Use até 120 caracteres.'),
  email: z.union([z.literal(''), z.email('Informe um e-mail válido.').max(254)]),
})

type Campos = z.infer<typeof esquema>

/** O que o pai recebe. Sem consentimento, nome e e-mail vêm sempre vazios (LGPD). */
export type ValorIdentificacao = Campos

interface Props {
  valor?: ValorIdentificacao
  /** `valido` é false se o e-mail foi preenchido com formato inválido. */
  aoMudar: (valor: ValorIdentificacao, valido: boolean) => void
}

const VAZIO: ValorIdentificacao = { consentimento: false, nome: '', email: '' }

export function BlocoIdentificacao({ valor = VAZIO, aoMudar }: Props) {
  // React Hook Form guarda o estado do formulário e valida com o esquema Zod.
  const {
    register,
    control,
    formState: { errors },
  } = useForm<Campos>({
    resolver: zodResolver(esquema),
    defaultValues: valor,
    mode: 'onChange',
  })

  const campos = useWatch({ control }) as Campos
  const consentimento = campos.consentimento ?? false

  // useEffectEvent: sempre chama a versão mais recente de `aoMudar` sem
  // re-disparar o efeito a cada render do pai.
  const avisar = useEffectEvent((c: Campos) => {
    // Sem consentimento, descartamos nome e e-mail (AGENTS.md, seção 7).
    if (!c.consentimento) {
      aoMudar({ consentimento: false, nome: '', email: '' }, true)
      return
    }
    const resultado = esquema.safeParse(c)
    aoMudar(
      { consentimento: true, nome: c.nome?.trim() ?? '', email: c.email?.trim() ?? '' },
      resultado.success,
    )
  })

  useEffect(() => {
    avisar(campos)
  }, [campos.consentimento, campos.nome, campos.email]) // eslint-disable-line react-hooks/exhaustive-deps

  return (
    <form className="space-y-5" noValidate onSubmit={(e) => e.preventDefault()}>
      <p className="text-xl">
        Se quiser, deixe seu nome e e-mail. É totalmente opcional e não muda a sua avaliação.
      </p>

      <label className="flex cursor-pointer items-start gap-4 rounded-xl border border-border p-4 text-xl has-[:focus-visible]:ring-3 has-[:focus-visible]:ring-ring/50">
        <input
          type="checkbox"
          className="mt-1 size-7 shrink-0 accent-primary"
          {...register('consentimento')}
        />
        <span>
          Autorizo o motel a guardar meu nome e e-mail para entrar em contato sobre esta avaliação.
          Posso pedir a exclusão desses dados a qualquer momento (LGPD).
        </span>
      </label>

      {consentimento && (
        <div className="space-y-5">
          <div className="space-y-2">
            <label htmlFor="ident-nome" className="block text-xl font-medium">
              Nome (opcional)
            </label>
            <input
              id="ident-nome"
              type="text"
              autoComplete="off"
              className={classeCampo}
              aria-invalid={errors.nome ? true : undefined}
              {...register('nome')}
            />
          </div>
          <div className="space-y-2">
            <label htmlFor="ident-email" className="block text-xl font-medium">
              E-mail (opcional)
            </label>
            <input
              id="ident-email"
              type="email"
              autoComplete="off"
              className={classeCampo}
              aria-invalid={errors.email ? true : undefined}
              aria-describedby={errors.email ? 'ident-email-erro' : undefined}
              {...register('email')}
            />
            {errors.email && (
              <p id="ident-email-erro" role="alert" className="text-lg text-destructive">
                {errors.email.message}
              </p>
            )}
          </div>
        </div>
      )}
    </form>
  )
}
