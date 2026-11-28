package br.uffs.cc.jarena;

public class AgenteEspectral extends Agente
{
	public AgenteEspectral(Integer x, Integer y, Integer energia) {
		super(x, y, energia);
		setDirecao(geraDirecaoAleatoria());
		System.out.println("[Agente "+ getId() + "] Criado! posicao: (" + getX() + "," +getY() + ") Energia: " + getEnergia()+"Cambio");
	}
	
	@Override
	public void pensa() {
		if(!podeMoverPara(getDirecao())) {
			setDirecao(geraDirecaoAleatoria());
		}
		
		if(podeDividir() && getEnergia() >= 800) {
			divide();
		}
	}
	
	@Override
	public void recebeuEnergia() {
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
