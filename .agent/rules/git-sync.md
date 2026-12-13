# Regra Obrigatória de Sincronização Git & GitHub
1. Mantenha sempre a cópia local (`main`) e o repositório remoto (`origin/main` em `https://github.com/SamuelFonsecaUp/Last-on-the-Moon`) 100% atualizados e sincronizados.
2. Ao concluir qualquer tarefa, correção ou implementação neste projeto (após validar o `build` / `runData` quando aplicável), execute:
   - `git status -s` para conferir todas as alterações;
   - `git add -A` e `git commit -m "<título descritivo em português>"` para commitar tudo (todos os títulos de commit e textos no GitHub devem ser em **português**, mantendo o código e nomes de classes em inglês);
   - `git push origin main` (fazendo `git pull --rebase origin main` antes, se o remoto tiver commits novos).
3. Sempre confirme no final da resposta que o commit e o push foram realizados com sucesso.
