# Configuração de Upload de Arquivos Grandes (50GB)

## 📋 Resumo
Esta aplicação está configurada para suportar upload de arquivos de até **50GB**.

## ⚙️ Configurações Implementadas

### 1. **application.yaml**
```yaml
spring:
  servlet:
    multipart:
      enabled: true
      max-file-size: 50GB           # Tamanho máximo por arquivo
      max-request-size: 50GB        # Tamanho máximo da requisição
      file-size-threshold: 100MB    # Threshold para gravar no disco
      location: ${java.io.tmpdir}   # Diretório temporário

server:
  tomcat:
    max-http-post-size: 50GB        # Limite do Tomcat para POST
    max-save-post-size: 50GB        # Limite para salvar POST
    max-http-header-size: 8KB       # Tamanho máximo do header
  max-http-header-size: 8KB
```

### 2. **FileUploadConfig.java**
- Configuração Java adicional para MultipartResolver
- Definição programática dos limites de upload
- Configuração de diretório temporário

### 3. **FileValidationUtil.java**
- Validação de tamanho de arquivo
- Validação de tipos de arquivo permitidos
- Validação de nome de arquivo
- Formatação de tamanho legível

### 4. **FileService.java**
- Validação automática antes do upload
- Tratamento de erros de validação

## 🚀 Como Usar

### Upload via API REST
```bash
curl -X POST \
  http://localhost:8080/v1/files \
  -H 'Content-Type: multipart/form-data' \
  -F 'file=@/caminho/para/arquivo-grande.zip'
```

### Upload via Frontend
```javascript
const formData = new FormData();
formData.append('file', fileInput.files[0]);

fetch('/v1/files', {
  method: 'POST',
  body: formData
})
.then(response => response.json())
.then(data => console.log(data));
```

## 📊 Limitações e Considerações

### **Tipos de Arquivo Permitidos**
- Imagens: JPEG, PNG, GIF, BMP, WebP, SVG
- Vídeos: MP4, AVI, MKV, MOV, WMV, FLV, WebM
- Documentos: PDF, Word, Excel, PowerPoint, TXT, CSV, HTML, CSS, JS
- Comprimidos: ZIP, RAR, 7Z, GZIP, TAR
- Outros: JSON, XML, arquivos binários

### **Requisitos de Sistema**
- **RAM**: Recomendado mínimo 8GB para arquivos grandes
- **Espaço em Disco**: Suficiente no diretório temporário
- **MinIO**: Configurado para armazenamento distribuído

### **Performance**
- Arquivos > 100MB são gravados diretamente no disco
- Upload assíncrono recomendado para arquivos > 1GB
- Monitoramento de progresso via WebSocket (futuro)

## ⚠️ Configurações de Produção

### **Segurança**
```yaml
# Para produção, configure limites específicos:
spring:
  servlet:
    multipart:
      max-file-size: 10GB  # Ajuste conforme necessário
```

### **MinIO em Produção**
- Configure cluster MinIO para alta disponibilidade
- Use SSL/TLS (secure: true)
- Configure backup automático
- Monitore espaço disponível

### **Nginx (se usando proxy reverso)**
```nginx
client_max_body_size 50G;
proxy_read_timeout 300s;
proxy_connect_timeout 300s;
proxy_send_timeout 300s;
```

## 🔧 Troubleshooting

### **Erro: "Arquivo muito grande"**
- Verifique configurações no application.yaml
- Confirme limites do Tomcat
- Verifique espaço no diretório temporário

### **Erro: "Timeout durante upload"**
- Aumente timeouts do cliente
- Configure proxy reverso adequadamente
- Use upload resumível para arquivos muito grandes

### **Erro: "Sem espaço em disco"**
- Configure location do multipart para disco com mais espaço
- Implemente limpeza automática de arquivos temporários
- Monitore uso de disco

## 📈 Métricas e Monitoramento

### **Logs Importantes**
```bash
# Upload bem-sucedido
INFO  - Arquivo 'arquivo.zip' enviado com sucesso

# Erro de validação
ERROR - Arquivo inválido: Arquivo muito grande

# Erro de MinIO
ERROR - Erro ao enviar arquivo 'arquivo.zip'
```

### **Monitoramento Recomendado**
- Uso de CPU durante uploads
- Uso de memória da JVM
- Espaço disponível em disco
- Latência de upload para MinIO
- Taxa de erro de upload

## 🔄 Próximos Passos

1. **Upload Resumível**: Implementar chunked upload
2. **Progress Tracking**: WebSocket para progresso em tempo real
3. **Compressão**: Compressão automática para certos tipos
4. **Deduplicação**: Evitar arquivos duplicados
5. **Virus Scan**: Integração com antivírus
