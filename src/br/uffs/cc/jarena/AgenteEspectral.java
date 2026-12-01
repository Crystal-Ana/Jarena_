package br.uffs.cc.jarena;

public class AgenteEspectral extends Agente
{
	private boolean estaAbsorvendo = false;
	private boolean estaEmCombate = false;
	private boolean alvosAqui = false;
	private int alvoY;
	private int alvoX;
	private boolean temAlvoIgnorado = false;
	private int alvoIgnoradoX;
	private int alvoIgnoradoY;
	private boolean buscandoEnergia = true;
	private boolean estaNaZonaSegura = false;
	private boolean dividiuNestaVisita = false;
	private int turnosAndando = 0;
	private int turnosParado = 0;
	private boolean emPausaEconomia = false;
	private final boolean grupoExplorador;
	private int contadorEconomiaReserva = 0;
	private final int ZONA_CENTRO_X = 350;
	private final int ZONA_CENTRO_Y = 400;
	private final int ZONA_RAIO	 = 150;
	private final int ENERGIA_MINIMA_PARA_DIVIDIR = 1020;
	private final int ENERGIA_MINIMA_PARA_ATACAR = 500;
	private final int ENERGIA_MINIMA_PARA_FUGIR = 500;
	private final int ENERGIA_MINIMA_PARA_SEGUIR_ALVO = 100;
	private final int DISTANCIA_MAXIMA_COGUMELO = 125;
	private final double CHANCE_MUDAR_DIRECAO = 0.05;

	public AgenteEspectral(Integer x, Integer y, Integer energia) {
		super(x, y, energia);
		// A arena intercala os 15 Espectrals com os 15 inimigos; IDs alternados
		// dividem os Espectrals iniciais em dois grupos de 7 e 8 agentes.
		// Somente exploradores se dividem, então seus clones também exploram.
		grupoExplorador = getId() > 33 || getId() % 4 == 3;
		setDirecao(geraDirecaoAleatoria());
		System.out.println("[Agente "+ getId() + "] Criado! posicao: (" + getX() + "," +getY() + ") Energia: " + getEnergia()+" Cambio");
	}

	private void checaZonaSegura(){
        if(estaNaZonaSegura) return;
		if (getX() > (ZONA_CENTRO_X - ZONA_RAIO) && getX()< (ZONA_CENTRO_X+ZONA_RAIO) && getY() > (ZONA_CENTRO_Y - ZONA_RAIO) && getY() < (ZONA_CENTRO_Y + ZONA_RAIO)){
			estaNaZonaSegura = true;
		}
	}
	@Override
	public void pensa() {
		checaZonaSegura();
		if (estaAbsorvendo) {
			para();
			estaAbsorvendo = false;
			return;
		}
		dividiuNestaVisita = false;
		if (estaEmCombate) {
			if (getEnergia() < ENERGIA_MINIMA_PARA_FUGIR) {
				setDirecao(geraDirecaoAleatoria());
				return;
			}
			estaEmCombate = false;
			alvosAqui = false;
		}
		if (alvosAqui && getX() == alvoX && getY() == alvoY) {
			alvosAqui = false;
			temAlvoIgnorado = true;
			alvoIgnoradoX = alvoX;
			alvoIgnoradoY = alvoY;
			para();
			return;
		}
		if (alvosAqui) {
			if (getX() < alvoX) setDirecao(DIREITA);
			else if (getX() > alvoX) setDirecao(ESQUERDA);
			else if (getY() < alvoY) setDirecao(BAIXO);
			else if (getY() > alvoY) setDirecao(CIMA);
			if (getX() == alvoX && getY() == alvoY) {
				alvosAqui = false;
				temAlvoIgnorado = true;
				alvoIgnoradoX = alvoX;
				alvoIgnoradoY = alvoY;
				para();
				return;
			}
			if (!podeMoverPara(getDirecao())) {
				setDirecao(geraDirecaoAleatoria());
				alvosAqui = false;
				temAlvoIgnorado = true;
				alvoIgnoradoX = alvoX;
				alvoIgnoradoY = alvoY;
			}
			turnosAndando = 0;
			turnosParado = 0;
			emPausaEconomia = false;
			return;
		}
		if (!grupoExplorador) {
			moveReserva();
			return;
		}
		if (getEnergia() <= 350) {
			para();
			return;
		}
		if (getEnergia() > 350) {
			if (emPausaEconomia) {
				turnosParado++;
				if (turnosParado < 8) { para(); return; }
				emPausaEconomia = false;
				turnosParado = 0;
				turnosAndando = 0;
			} else if (turnosAndando >= 3) {
				emPausaEconomia = true;
				turnosParado = 0;
				para();
				return;
			}
		}
		if (buscandoEnergia) {
			if (getEnergia() > ENERGIA_MINIMA_PARA_ATACAR) buscandoEnergia = false;
			else if (Math.random() < 0.1) enviaMensagem("Buscando_mushroowwns " + getX() + " " + getY());
		}
		if (!estaNaZonaSegura) {
			boolean linhaX = Math.random() < 0.5;
			int direcao = getDirecao();
			if (linhaX) {
				if (getX() < ZONA_CENTRO_X) direcao = DIREITA;
				else if (getX() > ZONA_CENTRO_X) direcao = ESQUERDA;
				else if (getY() < ZONA_CENTRO_Y) direcao = BAIXO;
				else if (getY() > ZONA_CENTRO_Y) direcao = CIMA;
			} else {
				if (getY() < ZONA_CENTRO_Y) direcao = BAIXO;
				else if (getY() > ZONA_CENTRO_Y) direcao = CIMA;
				else if (getX() < ZONA_CENTRO_X) direcao = DIREITA;
				else if (getX() > ZONA_CENTRO_X) direcao = ESQUERDA;
			}
			setDirecao(direcao);
		} else {
			if (!podeMoverPara(getDirecao())) setDirecao(geraDirecaoAleatoria());
			if (Math.random() < CHANCE_MUDAR_DIRECAO) setDirecao(geraDirecaoAleatoria());
			if (!buscandoEnergia && getEnergia() > ENERGIA_MINIMA_PARA_ATACAR && Math.random() < 0.2) setDirecao(geraDirecaoAleatoria());
		}
		if (!podeMoverPara(getDirecao())) setDirecao(geraDirecaoAleatoria());
		turnosAndando++;
		if (turnosAndando >= 3) emPausaEconomia = true;
	}

	private void moveReserva() {
		contadorEconomiaReserva++;
		if (contadorEconomiaReserva % 3 != 0) {
			para();
			return;
		}

		if (!podeMoverPara(getDirecao())) {
			int[] direcoes = {CIMA, DIREITA, BAIXO, ESQUERDA};
			for (int direcao : direcoes) {
				if (direcao != getDirecao() && podeMoverPara(direcao)) {
					setDirecao(direcao);
					return;
				}
			}
			para();
		} else if (Math.random() < 0.03) {
			int[] direcoes = {CIMA, DIREITA, BAIXO, ESQUERDA};
			int inicio = (int) (Math.random() * direcoes.length);
			for (int i = 0; i < direcoes.length; i++) {
				int direcao = direcoes[(inicio + i) % direcoes.length];
				if (podeMoverPara(direcao)) {
					setDirecao(direcao);
					return;
				}
			}
		}
	}

	@Override
	public void recebeuEnergia() {
		// Invocado sempre que o agente recebe energia.
		System.out.println("[Agente "+ getId()+ "] ACHEI MUSHROOWNS! Recarregando... Energia "+ getEnergia()+" Câmbio");
		this.estaAbsorvendo = true;
		temAlvoIgnorado = false;
		para();
		enviaMensagem("Achei_Mushroownss " + getX() + " "+ getY() + " " + getId());
		if (getEnergia() > ENERGIA_MINIMA_PARA_ATACAR){
			this.buscandoEnergia = false;
		}
		if (grupoExplorador && !dividiuNestaVisita && podeDividir() && getEnergia() > ENERGIA_MINIMA_PARA_DIVIDIR){
			dividiuNestaVisita = true;
			divide();
		}
	}
	
	@Override
	public void tomouDano(int energiaRestanteInimigo) {
		System.out.println("[Agente "+ getId() + "] Ai! EM combate! Minha energia.."+ getEnergia()+ "| Inimigo: " + energiaRestanteInimigo +" Câmbio");
		this.estaEmCombate = true;
		if(getEnergia() < ENERGIA_MINIMA_PARA_FUGIR){
			System.out.println("[Agente "+ getId()+ "] Fugindo! INimigo muito forte! Câmbio.");
			enviaMensagem("inimigo_forte " + getX() + " " + getY());
			setDirecao(geraDirecaoAleatoria());
		}
		// Invocado quando o agente está na mesma posição que um agente inimigo
		// e eles estão batalhando (ambos tomam dano).
	}
	
	@Override
	public void ganhouCombate() {
		System.out.println("[Agente " + getId()+ "] VITÓRIA! Ganhei no combate! Energia atual: "+ getEnergia()+" Câmbio");
		enviaMensagem("inimigo_morto " + getX() + " " + getY());
		setDirecao(geraDirecaoAleatoria());
		// Invocado se estamos batalhando e nosso inimigo morreu.
	}
	
	@Override
        @SuppressWarnings("UnnecessaryReturnStatement")
	public void recebeuMensagem(String msg) {
		// Invocado sempre que um agente aliado próximo envia uma mensagem.
		if (msg == null) return;
		

		String[] partes = msg.split(" ");
		if (partes.length < 3){
			
			return;
		} 
		String tipo = partes[0];
		int x,y;
		try {
			x = Integer.parseInt(partes[1]);
			y = Integer.parseInt(partes[2]);
		} catch (NumberFormatException e){
			
			return;
		}
		switch (tipo) {
			case "Achei_Mushroownss" -> {
				int distancia = Math.abs(getX() - x) + Math.abs(getY() - y);
				int passosAteAlvo = (distancia + Constants.ENTIDADE_VELOCIDADE - 1) / Constants.ENTIDADE_VELOCIDADE;
				boolean modoEconomia = !grupoExplorador || getEnergia() <= 350;
				int distanciaMaxima = modoEconomia ? 6 * Constants.ENTIDADE_VELOCIDADE : DISTANCIA_MAXIMA_COGUMELO;
				double chanceSeguir = 1.0;
				if (modoEconomia && passosAteAlvo > 3 && passosAteAlvo <= 5) chanceSeguir = 0.5;
				else if (modoEconomia && passosAteAlvo == 6) chanceSeguir = 0.25;
				if (getEnergia() >= ENERGIA_MINIMA_PARA_SEGUIR_ALVO
						&& (!modoEconomia || passosAteAlvo <= 6)
						&& distancia <= distanciaMaxima
						&& !alvosAqui && !estaAbsorvendo
						&& (!temAlvoIgnorado || x != alvoIgnoradoX || y != alvoIgnoradoY)
						&& (x != getX() || y != getY())) {
					if (Math.random() <= chanceSeguir) {
						alvosAqui = true;
						alvoX = x;
						alvoY = y;
						temAlvoIgnorado = false;
						emPausaEconomia = false;
						turnosAndando = 0;
						turnosParado = 0;
					} else {
						temAlvoIgnorado = true;
						alvoIgnoradoX = x;
						alvoIgnoradoY = y;
					}
				}
			}
			case "Buscando_mushroowwns" -> {
                if (grupoExplorador && buscandoEnergia && !alvosAqui && !estaAbsorvendo) setDirecao(geraDirecaoAleatoria());
            }
            case "inimigo_forte" -> {
                if (getX() == x && getY() == y) setDirecao(geraDirecaoAleatoria());
                else if (getEnergia() < ENERGIA_MINIMA_PARA_ATACAR && Math.random() < 0.3) setDirecao(geraDirecaoAleatoria());
            }
            case "inimigo_morto" -> {
                if (Math.random() < 0.5) setDirecao(geraDirecaoAleatoria());
            }
        }
	}

	@Override
	public String getEquipe() {
		// Definimos que o nome da equipe do agente é "Espectral".
		return "Espectral";
	}
}
