import { useState, type FormEvent } from "react";
import { Link, useNavigate } from "react-router-dom";
import { api } from "../lib/api";

type AuthResponse = {
  token: string;
  userId: number;
  userName: string;
  name: string;
};

export default function SignUp() {
  const navigate = useNavigate();
  const [step, setStep] = useState<1 | 2>(1);
  const [form, setForm] = useState({
    name: "",
    userName: "",
    mail: "",
    phone: "",
    password: "",
    bio: "",
    profileLink: "",
  });
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  function update<K extends keyof typeof form>(key: K, value: string) {
    setForm((s) => ({ ...s, [key]: value }));
  }

  function nextStep(e: FormEvent) {
    e.preventDefault();
    setError(null);
    if (!form.name || !form.userName || !form.mail || !form.password) {
      setError("Preencha nome, usuário, e-mail e senha");
      return;
    }
    if (!form.mail.includes("@")) {
      setError("E-mail deve conter @");
      return;
    }
    if (form.password.length < 6) {
      setError("Senha deve ter no mínimo 6 caracteres");
      return;
    }
    setStep(2);
  }

  async function handleSubmit(e: FormEvent) {
    e.preventDefault();
    setError(null);
    setLoading(true);
    try {
      const { data } = await api.post<AuthResponse>("/users/signup", form);
      localStorage.setItem("teachgram_token", data.token);
      localStorage.setItem("teachgram_user", JSON.stringify(data));
      navigate("/feed");
    } catch (err: any) {
      setError(err?.response?.data?.message ?? "Falha ao cadastrar");
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="flex min-h-screen items-center justify-center bg-white px-4">
      <form
        onSubmit={step === 1 ? nextStep : handleSubmit}
        className="w-full max-w-sm"
      >
        <h1 className="text-center text-3xl font-bold text-coral">Teachgram</h1>
        <p className="mt-2 text-center text-sm text-gray-500">
          Cadastro — Passo {step} de 2
        </p>

        {step === 1 ? (
          <div className="mt-8 space-y-4">
            <input
              type="text"
              placeholder="Nome completo"
              value={form.name}
              onChange={(e) => update("name", e.target.value)}
              required
              className="w-full rounded-lg border border-gray-300 px-4 py-3 text-sm focus:border-coral focus:outline-none"
            />
            <input
              type="text"
              placeholder="Nome de usuário"
              value={form.userName}
              onChange={(e) => update("userName", e.target.value)}
              required
              className="w-full rounded-lg border border-gray-300 px-4 py-3 text-sm focus:border-coral focus:outline-none"
            />
            <input
              type="email"
              placeholder="E-mail"
              value={form.mail}
              onChange={(e) => update("mail", e.target.value)}
              required
              className="w-full rounded-lg border border-gray-300 px-4 py-3 text-sm focus:border-coral focus:outline-none"
            />
            <input
              type="password"
              placeholder="Senha (mín. 6)"
              value={form.password}
              onChange={(e) => update("password", e.target.value)}
              required
              minLength={6}
              className="w-full rounded-lg border border-gray-300 px-4 py-3 text-sm focus:border-coral focus:outline-none"
            />
          </div>
        ) : (
          <div className="mt-8 space-y-4">
            <input
              type="tel"
              placeholder="Telefone (opcional)"
              value={form.phone}
              onChange={(e) => update("phone", e.target.value)}
              className="w-full rounded-lg border border-gray-300 px-4 py-3 text-sm focus:border-coral focus:outline-none"
            />
            <input
              type="url"
              placeholder="Link da foto de perfil (opcional)"
              value={form.profileLink}
              onChange={(e) => update("profileLink", e.target.value)}
              className="w-full rounded-lg border border-gray-300 px-4 py-3 text-sm focus:border-coral focus:outline-none"
            />
            <textarea
              placeholder="Bio (opcional)"
              value={form.bio}
              onChange={(e) => update("bio", e.target.value)}
              rows={3}
              maxLength={500}
              className="w-full rounded-lg border border-gray-300 px-4 py-3 text-sm focus:border-coral focus:outline-none"
            />
          </div>
        )}

        {error && <p className="mt-3 text-sm text-red-600">{error}</p>}

        <div className="mt-6 flex gap-3">
          {step === 2 && (
            <button
              type="button"
              onClick={() => setStep(1)}
              className="w-1/3 rounded-lg border border-gray-300 py-3 text-sm font-semibold text-gray-700 hover:bg-gray-50"
            >
              Voltar
            </button>
          )}
          <button
            type="submit"
            disabled={loading}
            className="flex-1 rounded-lg bg-coral py-3 text-sm font-semibold text-white transition hover:bg-coral-dark disabled:opacity-60"
          >
            {loading
              ? "Enviando..."
              : step === 1
              ? "Continuar"
              : "Criar conta"}
          </button>
        </div>

        <p className="mt-6 text-center text-sm text-gray-600">
          Já tem conta?{" "}
          <Link to="/login" className="font-semibold text-coral hover:underline">
            Entrar
          </Link>
        </p>
      </form>
    </div>
  );
}
