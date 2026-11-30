package contas;

/*
 * Valores monetários exatos. add soma, subtract subtrai e compareTo compara. Cada operação devolve
 * um resultado; os números são imutáveis.
 */
import java.math.BigDecimal;
/*
 * Datas sem horário. Permite conferir vencimentos e comparar datas sem fazer cálculos manuais de
 * dias e meses.
 */
import java.time.LocalDate;

/**
 * Guarda os dados de uma conta. Os getters leem os atributos e os setters
 * alteram descrição, beneficiário, valor e vencimento, sempre validando os
 * dados.
 */
public class Conta {

    /**
     * Identificador da conta. private restringe o acesso e final permite
     * atribuir a referência apenas na inicialização ou no construtor. Não
     * existe setDocumento.
     */
    private final String documento;
    /**
     * Texto atual da despesa, validado e atualizado por alterar. getDescricao
     * apenas o consulta.
     */
    private String descricao;
    /**
     * Destinatário do pagamento. alterar atualiza o texto e getBeneficiario
     * permite a leitura.
     */
    private String beneficiario;
    /**
     * Valor original da obrigação. As baixas não reduzem este atributo; o saldo
     * é calculado separadamente.
     */
    private BigDecimal valor;
    /**
     * Soma das baixas já confirmadas. O texto "0.00" cria um decimal exato.
     * pagar soma novos valores a esse acumulado.
     */
    private BigDecimal valorPago = new BigDecimal("0.00");
    /**
     * Data da obrigação. LocalDate não guarda horário e não permite modificar a
     * própria instância.
     */
    private LocalDate vencimento;

    /**
     * Construtor: cria uma conta com documento, descrição, beneficiário, valor
     * e vencimento. Construtor tem o mesmo nome da classe e não declara tipo de
     * retorno.
     *
     * @param documento identificador obrigatório da conta; a verificação de
     * duplicidade ocorre em CadastroContas.incluir
     * @param descricao texto que identifica a despesa
     * @param beneficiario pessoa ou empresa que receberá o pagamento
     * @param valor valor original positivo, com no máximo duas casas decimais
     * significativas
     * @param vencimento data em que a obrigação vence; não pode ser null
     * @throws IllegalArgumentException se faltar um texto ou vencimento, ou se
     * o valor não atender às regras
     */
    public Conta(String documento, String descricao, String beneficiario,
            BigDecimal valor, LocalDate vencimento) {
        this.documento = textoObrigatorio(documento);
        alterar(descricao, beneficiario, valor, vencimento);
    }

    /**
     * Atualiza os dados editáveis de uma conta. Valida todos os dados antes e
     * depois usa os setters, para a conta não ficar alterada pela metade.
     *
     * @param descricao nova descrição obrigatória
     * @param beneficiario novo beneficiário obrigatório
     * @param valor novo valor original, positivo e não inferior ao total já
     * pago
     * @param vencimento novo vencimento não nulo
     * @throws IllegalArgumentException se qualquer dado recebido violar as
     * regras da conta
     */
    public void alterar(String descricao, String beneficiario,
            BigDecimal valor, LocalDate vencimento) {
        String novaDescricao = textoObrigatorio(descricao);
        String novoBeneficiario = textoObrigatorio(beneficiario);
        validarValor(valor);
        if (valor.compareTo(valorPago) < 0) {
            throw new IllegalArgumentException("O valor não pode ser menor que o total já pago.");
        }
        if (vencimento == null) {
            throw new IllegalArgumentException("Informe a data de vencimento.");
        }

        setDescricao(novaDescricao);
        setBeneficiario(novoBeneficiario);
        setValor(valor);
        setVencimento(vencimento);
    }

    /**
     * Registra uma nova baixa parcial ou total. Atualiza o acumulado valorPago,
     * que depois será usado pelo getter getSaldo.
     *
     * @param pagamento quantia desta baixa; não representa o total acumulado
     * @throws IllegalArgumentException se o pagamento for inválido ou
     * ultrapassar o saldo
     */
    public void pagar(BigDecimal pagamento) {
        validarValor(pagamento);
        if (pagamento.compareTo(getSaldo()) > 0) {
            throw new IllegalArgumentException("O pagamento não pode superar o saldo devedor.");
        }
        valorPago = valorPago.add(pagamento).setScale(2);
    }

    /**
     * Função auxiliar privada e estática que valida e prepara um texto. Não
     * precisa ler atributos de uma conta para executar.
     *
     * @param texto texto recebido de um construtor ou método de alteração
     * @return texto sem espaços nas extremidades
     * @throws IllegalArgumentException se o argumento for null, vazio ou
     * contiver apenas espaços
     */
    private static String textoObrigatorio(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            throw new IllegalArgumentException("Preencha todos os campos de texto.");
        }
        return texto.trim();
    }

    /**
     * Verifica a regra monetária usada tanto pelo valor original quanto pelos
     * pagamentos.
     *
     * @param valor número decimal a validar
     * @throws IllegalArgumentException se o valor não for positivo ou exceder a
     * precisão permitida
     */
    private static void validarValor(BigDecimal valor) {
        if (valor == null || valor.signum() <= 0) {
            throw new IllegalArgumentException("O valor deve ser maior que zero.");
        }
        if (valor.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException("Use no máximo duas casas decimais.");
        }
    }

    /**
     * Getter: devolve o identificador da conta. Exemplo: Uma conta criada com
     * documento "001" devolve "001". Apenas devolve o atributo; não solicita
     * dados nem altera a conta.
     *
     * @return o identificador da conta
     */
    public String getDocumento() {
        return documento;
    }

    /**
     * Getter: devolve a descrição atual da despesa. Exemplo: Depois de alterar
     * a descrição para "Internet empresarial", este getter devolve esse novo
     * texto. Apenas devolve o atributo; não solicita dados nem altera a conta.
     *
     * @return a descrição atual da despesa
     */
    public String getDescricao() {
        return descricao;
    }

    /**
     * Getter: devolve o beneficiário atual da conta. Exemplo: Uma conta de
     * energia cadastrada para "Fornecedor A" devolve "Fornecedor A". Apenas
     * devolve o atributo; não solicita dados nem altera a conta.
     *
     * @return o beneficiário atual da conta
     */
    public String getBeneficiario() {
        return beneficiario;
    }

    /**
     * Getter: devolve o valor original ou o valor redefinido por alterar.
     * Exemplo: Depois de pagar 150.00 de uma conta de 500.00, getValor()
     * continua devolvendo 500.00. Apenas devolve o atributo; não solicita dados
     * nem altera a conta.
     *
     * @return o valor original ou o valor redefinido por alterar
     */
    public BigDecimal getValor() {
        return valor;
    }

    /**
     * Getter: devolve a soma de todos os pagamentos registrados. Exemplo: Após
     * pagamentos de 150.00 e 50.00, este getter devolve 200.00. Apenas devolve
     * o atributo; não solicita dados nem altera a conta.
     *
     * @return a soma de todos os pagamentos registrados
     */
    public BigDecimal getValorPago() {
        return valorPago;
    }

    /**
     * Getter calculado: devolve quanto ainda falta pagar. Diferentemente dos
     * outros getters, realiza uma subtração a cada chamada. Exemplo: Com valor
     * 500.00 e valorPago 150.00, getSaldo() devolve 350.00. Com valorPago
     * 500.00, devolve 0.00. Não existe atributo saldo: o método calcula valor
     * menos valorPago sem modificar os dados.
     *
     * @return saldo devedor atual; zero significa que a conta está quitada
     */
    public BigDecimal getSaldo() {
        return valor.subtract(valorPago);
    }

    /**
     * Getter: devolve a data atual de vencimento. Exemplo: Uma conta com
     * vencimento em 10/11/2026 devolve o LocalDate correspondente a esse dia.
     * Apenas devolve o atributo; não solicita dados nem altera a conta.
     *
     * @return a data atual de vencimento
     */
    public LocalDate getVencimento() {
        return vencimento;
    }

    /**
     * Setter: troca a descrição da despesa. Não aceita texto vazio.
     *
     * @param descricao nova descrição da despesa
     * @throws IllegalArgumentException se a descrição estiver vazia
     */
    public void setDescricao(String descricao) {
        this.descricao = textoObrigatorio(descricao);
    }

    /**
     * Setter: troca o beneficiário da conta. Não aceita texto vazio.
     *
     * @param beneficiario novo beneficiário da conta
     * @throws IllegalArgumentException se o beneficiário estiver vazio
     */
    public void setBeneficiario(String beneficiario) {
        this.beneficiario = textoObrigatorio(beneficiario);
    }

    /**
     * Setter: troca o valor original da conta. Exemplo: uma conta de 500.00 com
     * 150.00 pagos aceita setValor(300.00), mas recusa setValor(100.00).
     *
     * @param valor novo valor, maior que zero e com no máximo duas casas
     * decimais
     * @throws IllegalArgumentException se o valor for inválido ou menor que o
     * total pago
     */
    public void setValor(BigDecimal valor) {
        validarValor(valor);
        if (valor.compareTo(valorPago) < 0) {
            throw new IllegalArgumentException("O valor não pode ser menor que o total já pago.");
        }
        this.valor = valor.setScale(2);
    }

    /**
     * Setter: troca a data de vencimento.
     *
     * @param vencimento nova data de vencimento
     * @throws IllegalArgumentException se a data não for informada
     */
    public void setVencimento(LocalDate vencimento) {
        if (vencimento == null) {
            throw new IllegalArgumentException("Informe a data de vencimento.");
        }
        this.vencimento = vencimento;
    }
}
