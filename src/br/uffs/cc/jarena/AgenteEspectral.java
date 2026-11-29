package br.uffs.cc.jarena;

public class AgenteEspectral extends Agente
{
	private boolean estaAbsorvendo = false;
	private boolean estaEmCombate = false;
	private boolean dividiuNestaVisita = false;
	private final int ENERGIA_MINIMA_PARA_DIVIDIR = 1020;
	private final int ENERGIA_MINIMA_PARA_ATACAR = 500;
	private final int ENERGIA_MINIMA_PARA_FUGIR = 500;

	public AgenteEspectral(Integer x, Integer y, Integer energia) {
		super(x, y, energia);
		setDirecao(geraDirecaoAleatoria());
		System.out.println("[Agente "+ getId() + "] Criado! posicao: (" + getX() + "," +getY() + ") Energia: " + getEnergia()+" Cambio");
	}
	
	@Override
	public void pensa() {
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
		}

		if(!podeMoverPara(getDirecao())) {
			setDirecao(geraDirecaoAleatoria());
		}
	}
	
	@Override
	public void recebeuEnergia() {
		System.out.println("[Agente "+ getId()+ "] ACHEI MUSHROOWNS! Recarregando... Energia "+ getEnergia()+" Câmbio");
		this.estaAbsorvendo = true;
		para();
		if (!dividiuNestaVisita && podeDividir() && getEnergia() > ENERGIA_MINIMA_PARA_DIVIDIR){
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
			setDirecao(geraDirecaoAleatoria());
		}
	}
	
	@Override
	public void ganhouCombate() {
		System.out.println("[Agente " + getId()+ "] VITÓRIA! Ganhei no combate! Energia atual: "+ getEnergia()+" Câmbio");
		setDirecao(geraDirecaoAleatoria());
	}
	
	@Override
	public void recebeuMensagem(String msg) {
	}
	
	@Override
	public String getEquipe() {
		return "Espectral";
	}
}