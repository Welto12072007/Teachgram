import { useState, type FormEvent } from "react";
import { Link, useNavigate } from "react-router-dom";
import { api } from "../lib/api";

type AuthResponse = {
  token: string;
  userId: number;
  userName: string;
  name: string;
};

export default function Login() {
  const navigate = useNavigate();
  const [userName, setUserName] = useState("");
  const [password, setPassword] = useState("");
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  async function handleSubmit(e: FormEvent) {
    e.preventDefault();
    setError(null);
    setLoading(true);
    try {
      const { data } = await api.post<AuthResponse>("/auth/login", {
        userName,
        password,
      });
      localStorage.setItem("teachgram_token", data.token);
      localStorage.setItem("teachgram_user", JSON.stringify(data));
      navigate("/feed");
    } catch (err: any) {
      setError(err?.response?.data?.message ?? "Falha ao fazer login");
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="flex min-h-screen items-center justify-center bg-white px-4">
      <form onSubmit={handleSubmit} className="w-full max-w-sm">
        <h1 className="text-center text-3xl font-bold text-coral">Teachgram</h1>
        <p className="mt-2 text-center text-sm text-gray-500">
          Faça login para continuar
        </p>

        <div className="mt-8 space-y-4">
          <input
            type="text"
            placeholder="Nome de usuário"
            value={userName}
            onChange={(e) => setUserName(e.target.value)}
            required
            className="w-full rounded-lg border border-gray-300 px-4 py-3 text-sm focus:border-coral focus:outline-none"
          />
          <input
            type="password"
            placeholder="Senha"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            required
            minLength={6}
            className="w-full rounded-lg border border-gray-300 px-4 py-3 text-sm focus:border-coral focus:outline-none"
          />
        </div>

        {error && (
          <p className="mt-3 text-sm text-red-600">{error}</p>
        )}

        <button
          type="submit"
          disabled={loading}
          className="mt-6 w-full rounded-lg bg-coral py-3 text-sm font-semibold text-white transition hover:bg-coral-dark disabled:opacity-60"
        >
          {loading ? "Entrando..." : "Entrar"}
        </button>

        <p className="mt-6 text-center text-sm text-gray-600">
          Ainda não tem conta?{" "}
          <Link to="/signup" className="font-semibold text-coral hover:underline">
            Cadastre-se
          </Link>
        </p>
      </form>
    </div>
  );
}
