package br.uffs.cc.jarena;

public class AgenteEspectral extends Agente
{
	private boolean estaAbsorvendo = false;
	private boolean dividiuNestaVisita = false;
	private final int ENERGIA_MINIMA_PARA_DIVIDIR = 1020;

	public AgenteEspectral(Integer x, Integer y, Integer energia) {
		super(x, y, energia);
		setDirecao(geraDirecaoAleatoria());
		System.out.println("[Agente "+ getId() + "] Criado! posicao: (" + getX() + "," +getY() + ") Energia: " + getEnergia()+"Cambio");
	}
	
	@Override
	public void pensa() {
		if (estaAbsorvendo) {
			para();
			estaAbsorvendo = false;
			return;
		}
		dividiuNestaVisita = false;

		if(!podeMoverPara(getDirecao())) {
			setDirecao(geraDirecaoAleatoria());
		}
	}
	
	@Override
	public void recebeuEnergia() {
		System.out.println("[Agente "+ getId()+ "] ACHEI MUSHROOWNS! Recarregando... Energia "+ getEnergia()+" CÃƒÆ’Ã†â€™Ãƒâ€šÃ‚Â¢mbio");
		this.estaAbsorvendo = true;
		para();
		if (!dividiuNestaVisita && podeDividir() && getEnergia() > ENERGIA_MINIMA_PARA_DIVIDIR){
			dividiuNestaVisita = true;
			divide();
		}
	}
	
	@Override
	public void tomouDano(int energiaRestanteInimigo) {
	}
	
	@Override
	public void ganhouCombate() {
	}
	
	@Override
	public void recebeuMensagem(String msg) {
	}
	
	@Override
	public String getEquipe() {
		return "Espectral";
	}
}
