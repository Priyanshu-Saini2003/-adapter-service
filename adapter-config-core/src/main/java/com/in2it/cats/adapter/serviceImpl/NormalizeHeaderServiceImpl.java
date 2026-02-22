package com.in2it.cats.adapter.serviceImpl;

import java.io.IOException;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;
import org.elasticsearch.action.bulk.BulkRequest;
import org.elasticsearch.action.bulk.BulkResponse;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.action.update.UpdateRequest;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.SearchHits;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.sort.SortOrder;
import org.elasticsearch.xcontent.XContentType;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.in2it.cats.adapter.constant.Constants;
import com.in2it.cats.adapter.dto.DataWarehousePreviewDTO;
import com.in2it.cats.adapter.dto.NormalizationDataResponseDTO;
import com.in2it.cats.adapter.dto.NormalizationMasterDTO;
import com.in2it.cats.adapter.dto.NormalizeHeaderDTO;
import com.in2it.cats.adapter.dto.PipelineOverviewDTO;
import com.in2it.cats.adapter.dto.ResponseDTO;
import com.in2it.cats.adapter.entity.NodeConfigurationDataEntity;
import com.in2it.cats.adapter.entity.NormalizationEntity;
import com.in2it.cats.adapter.entity.NormalizationEntity.HeaderMappings;
import com.in2it.cats.adapter.entity.NormalizationEntity.LookupSetting;
import com.in2it.cats.adapter.entity.WarehouseIndexSetEntity;
import com.in2it.cats.adapter.exception.CatsCustomException;
import com.in2it.cats.adapter.exception.ElasticCustomException;
import com.in2it.cats.adapter.master.entity.NormalizationLocalLocation;
import com.in2it.cats.adapter.repo.BucketRepository;
import com.in2it.cats.adapter.repo.NodeConfigurationRepository;
import com.in2it.cats.adapter.repo.NomalizationAccountingRepository;
import com.in2it.cats.adapter.repo.NomalizationCurrencyRepository;
import com.in2it.cats.adapter.repo.NomalizationDateRepository;
import com.in2it.cats.adapter.repo.NomalizationFractionRepository;
import com.in2it.cats.adapter.repo.NomalizationSpecialRepository;
import com.in2it.cats.adapter.repo.NomalizationTimeRepository;
import com.in2it.cats.adapter.repo.NormalizationLocalLocationRepository;
import com.in2it.cats.adapter.repo.NormalizationRepository;
import com.in2it.cats.adapter.repo.NormalizeHeaderRepository;
import com.in2it.cats.adapter.repo.PipelineRepository;
import com.in2it.cats.adapter.repo.WarehouseIndexSetRepository;
import com.in2it.cats.adapter.service.DataSourceService;
import com.in2it.cats.adapter.service.IndexCreationService;
import com.in2it.cats.adapter.service.NormalizeHeaderService;


@Service
@RequiredArgsConstructor
public class NormalizeHeaderServiceImpl implements NormalizeHeaderService {
	
	private static final Logger logger = LoggerFactory.getLogger(NormalizeHeaderServiceImpl.class);

    private final RestHighLevelClient restHighLevelClient;

    private final NodeConfigurationRepository nodeConfigurationRepository;

    private final NomalizationCurrencyRepository currencyRepository;

    private final NomalizationAccountingRepository accountingRepository;

    private final NomalizationDateRepository dateRepository;

    private final NomalizationTimeRepository timeRepository;

    private final NomalizationFractionRepository fractionRepository;

    private final NomalizationSpecialRepository specialRepository;


    private final NormalizationLocalLocationRepository localLocationRepository;

    private final WarehouseIndexSetRepository warehouseIndexSetRepository;

    private final IndexCreationService indexCreationService;


    
/**
 *  
 * @param indexName
 * @return
 * this method is used to get all custom index doc from nodeId_norm and apply normalization logic
 */
    public List<Map<String, Object>> getCustomIndexNormalizationLog(String indexName) {
        List<Map<String, Object>> listOfMap = new ArrayList<>();
        int pageSize = 2500;
        Object[] lastSortValue = null; 
        boolean hasMoreData = true;
        while (hasMoreData) {
            SearchRequest searchRequest = new SearchRequest();
            searchRequest.indices(indexName);
            SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
            sourceBuilder.size(pageSize);
            sourceBuilder.sort("timestamp", SortOrder.DESC); 
            
            if (lastSortValue != null) {
                sourceBuilder.searchAfter(lastSortValue);
            }
            
            searchRequest.source(sourceBuilder);
            SearchResponse searchResponse = null;
            try {
                searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
            } catch (Exception e) {
                e.printStackTrace();
                break; 
            }
            SearchHits hits = searchResponse.getHits();
            if (hits.getHits().length > 0) {
                for (SearchHit hit : hits) {
                    Map<String, Object> sourceMap = hit.getSourceAsMap();
                    listOfMap.add(sourceMap);  
                }
                lastSortValue = hits.getHits()[hits.getHits().length - 1].getSortValues();
                hasMoreData = hits.getHits().length == pageSize;
            } else {
                hasMoreData = false;
            }
        }

        return listOfMap;
    }

    
    

    public void addNormalizedHeader(List<Map<String, Object>> normalizedData, List<NormalizationEntity.HeaderMappings> headerMappingsList) {
        HashMap<String, Object> mapData = new HashMap<>();
       
        try {
        	
          List<Map<String, Object>> mapversion = normalizedData;
          
          headerMappingsList.forEach(customHederMaping -> {

        	NormalizationMasterDTO normalizationMasterDTO = new NormalizationMasterDTO();
        	Map<Object, Object> mapData2 = new HashMap<>();
            normalizationMasterDTO.setCustomHeaderName(customHederMaping.getHeaderName());
            normalizationMasterDTO.setNormalizationLogic(customHederMaping.getNormalizationLogicType());
            normalizationMasterDTO.setSelectedHeaderName(customHederMaping.getMappedHeaderName());
            normalizationMasterDTO.setConverterType(customHederMaping.getDataType());
            normalizationMasterDTO.setCustomHeaderDatatype(customHederMaping.getDataType());
            if (customHederMaping.getDataValue() != null) {

                normalizationMasterDTO.setThousandSeparator(customHederMaping.isThousandSeparator());
                normalizationMasterDTO.setCurrencyOrAccountingSymbol(customHederMaping.getDataValue());
                normalizationMasterDTO.setDateTimeFormat(customHederMaping.getLocalValue());
                normalizationMasterDTO.setDecimalPlaces(Integer.parseInt(customHederMaping.getDecimalPlace()));
            }

            if(customHederMaping.getLookupSetting()!=null && !customHederMaping.getLookupSetting().isEmpty()) {
          	  mapData2 = customHederMaping.getLookupSetting().stream()
                        .collect(Collectors.toMap(
                           lookupSetting -> lookupSetting.getLookupValue(),
                            lookupSetting -> {
                                String lookupDefault = lookupSetting.getDefaultValue();
                                return (lookupDefault != null && !lookupDefault.isEmpty()) ? lookupDefault : "";
                            }
                        ));
          	  
          	normalizationMasterDTO.setLookUpMap(mapData2);
          }

                String headerName = customHederMaping.getHeaderName();
        
                mapversion.forEach(mapValue->{
                	
                	 Map<String, Object> normalizationEvaluator = normalizationEvaluator((HashMap<String, Object>) mapValue, normalizationMasterDTO);
                	 mapValue.put(headerName, normalizationEvaluator.get(headerName));
                });


            });
        } catch (Exception e) {

            throw new CatsCustomException(new Exception(Constants.FAILED_TO_SAVE_NORMALIZED_HEADER),
                    HttpStatus.BAD_REQUEST.toString(), "data.does.not.exist");

        }

    }


    public HashMap<String, Object> normalizationEvaluator(HashMap<String, Object> dataMap, NormalizationMasterDTO normalizationMaster) {

        NormalizationMasterDTO normalizationMasterDTO = normalizationMaster;


        String selectedHeader = normalizationMasterDTO.getSelectedHeaderName();
        String customHeader = normalizationMasterDTO.getCustomHeaderName();
        Object obtainedValue = dataMap.get(selectedHeader);
        
        switch (normalizationMasterDTO.getNormalizationLogic()) {
        case Constants.LOOKUP:
        	Object normalizedValue = normalizationMasterDTO.getLookUpMap().get(obtainedValue);
        	if(normalizedValue!=null && normalizedValue!="") {
        		dataMap.put(customHeader,normalizedValue);	
        	}
        	else {
        		dataMap.put(customHeader,"");	
        	}
            break;

        case Constants.CONVERTER:

            dataMap =  converterLogic(dataMap,normalizationMasterDTO);
            break;
        case Constants.CONVERTER_LOOKUP:
        	 dataMap = converterLogic(dataMap, normalizationMasterDTO);  
        	 String customHeaderValue = (String) dataMap.get(customHeader); 
        	 Object normalizedConverter_lookUp = normalizationMasterDTO.getLookUpMap().get(customHeaderValue);   
        	 if(normalizedConverter_lookUp!=null&& normalizedConverter_lookUp!="") {
        		 dataMap.put(customHeader, normalizedConverter_lookUp);  
        	 }
        	 else {
             		dataMap.put(customHeader,"");	
             }
        	 
        	 break;
        default:
            
            dataMap.put(customHeader,obtainedValue);
      }

        return dataMap;
    }

    private HashMap<String, Object> converterLogic(HashMap<String, Object> dataMap, NormalizationMasterDTO normalizationMasterDTO) {

        String selectedHeader = normalizationMasterDTO.getSelectedHeaderName();
        String customHeader = normalizationMasterDTO.getCustomHeaderName();

        Object obtainedValue = dataMap.get(selectedHeader);
        Double obtainedoubledValue = null;

        if (obtainedValue instanceof String) {
            String stringValue = (String) obtainedValue;
            boolean isNumeric = stringValue.matches("-?\\d+(\\.\\d+)?");
            if(isNumeric) {
                try {   
            		obtainedoubledValue = Double.parseDouble(stringValue);  	
            	
            } catch (NumberFormatException e) {
            
                throw new CatsCustomException(new Exception(Constants.FAILED_TO_SAVE_NORMALIZED_HEADER),
                        HttpStatus.BAD_REQUEST.toString(), "value.is.not.a.valid.number");
            }
            }else {
            	normalizationMasterDTO.setConverterType("text");
            }
        
        }

        String customValue = "";

        switch (normalizationMasterDTO.getConverterType()) {
            case "number":
                customValue = formatNumber((Double) obtainedoubledValue,normalizationMasterDTO.getDecimalPlaces(),normalizationMasterDTO.isThousandSeparator() );
                dataMap.put(customHeader,customValue);
                break;

            case "currency":
            	customValue = formatCurrency((Double) obtainedoubledValue,normalizationMasterDTO.getDecimalPlaces(),normalizationMasterDTO.getCurrencyOrAccountingSymbol(),false);
                dataMap.put(customHeader,customValue);
                break;

            case "accounting":
                customValue = formatCurrency((Double) obtainedoubledValue,normalizationMasterDTO.getDecimalPlaces(),normalizationMasterDTO.getCurrencyOrAccountingSymbol(),true);
                dataMap.put(customHeader,customValue);
                break;

            case "dateTime":
                customValue = formatExcelDate((Double) obtainedoubledValue,normalizationMasterDTO.getDateTimeFormat());
                dataMap.put(customHeader,customValue);
                break;

            case "percentage":
                customValue = formatAsPercentage((Double) obtainedoubledValue,normalizationMasterDTO.getDecimalPlaces());
                dataMap.put(customHeader,customValue);
                break;

            case "fraction":
                customValue = decimalToFraction((Double) obtainedoubledValue,normalizationMasterDTO.getDecimalPlaces());
                dataMap.put(customHeader,customValue);
                break;

            case "scientific":
                customValue = formatToScientific((Double) obtainedoubledValue);
                dataMap.put(customHeader,customValue);
                break;

            default:

                dataMap.put(customHeader,obtainedValue);
        }


        return dataMap;
    }

    private String formatNumber(double number, int decimalPlaces, boolean seprator) {
    	DecimalFormat decimalFormat=null;
    	if(seprator) {
    		
            StringBuilder pattern = new StringBuilder("#,##0");
            if (decimalPlaces > 0) {
                pattern.append(".");
                for (int i = 0; i < decimalPlaces; i++) {
                    pattern.append("0");
                }
            }
             decimalFormat = new DecimalFormat(pattern.toString());
    	}
    	else {
            StringBuilder pattern = new StringBuilder("###0");
            if (decimalPlaces > 0) {
                pattern.append(".");
                for (int i = 0; i < decimalPlaces; i++) {
                    pattern.append("0");
                }
            }
            decimalFormat = new DecimalFormat(pattern.toString());
    	}
        return decimalFormat.format(number);
    }

    private String formatCurrency(double number, int decimalPlaces, String currencySymbol, boolean isAccounting) {
        StringBuilder pattern = new StringBuilder("###0");
        if (decimalPlaces > 0) {
            pattern.append(".");
            for (int i = 0; i < decimalPlaces; i++) {
                pattern.append("0");
            }
        }

        DecimalFormat decimalFormat = new DecimalFormat(pattern.toString());

        if(isAccounting){
            return currencySymbol + " " + decimalFormat.format(number);
        }
        return currencySymbol + decimalFormat.format(number);
    }

    private Date excelSerialNumberToDate(double serialNumber) {
        // Excel date system starts from January 1, 1900
        final long milliSeconds=1000;
        final int DAYS_FROM_1900_TO_1970 = 25569; // Difference in days between 1900 and 1970 epoch
        final long MILLIS_IN_A_DAY = 24 * 60 * 60 * milliSeconds;

        // Convert Excel serial number to milliseconds since January 1, 1970
        long millis = (long) ((serialNumber - DAYS_FROM_1900_TO_1970) * MILLIS_IN_A_DAY);
        return new Date(millis);
    }

    private String formatExcelDate(double serialNumber, String format) {
        Date date = excelSerialNumberToDate(serialNumber);
        SimpleDateFormat dateFormat = new SimpleDateFormat(format);
        return dateFormat.format(date);
    }

    private String formatAsPercentage(double number, int decimalPlaces) {
        StringBuilder pattern = new StringBuilder("##0");
        if (decimalPlaces > 0) {
            pattern.append(".");
            for (int i = 0; i < decimalPlaces; i++) {
                pattern.append("0");
            }
        }
        pattern.append("%");

        DecimalFormat decimalFormat = new DecimalFormat(pattern.toString());
        return decimalFormat.format(number);
    }

    private int gcd(int a, int b) {
        if (b == 0) {
            return a;
        }
        return gcd(b, a % b);
    }

    private String decimalToFraction(double value, int decimalPlaces) {

        int maxDenominator = (int) Math.pow(10, decimalPlaces);

        if (value == (long) value) {
            return String.valueOf((long) value);
        }

        boolean isNegative = value < 0;
        value = Math.abs(value);

        int numerator = (int) Math.round(value * maxDenominator);
        int denominator = maxDenominator;

        int gcd = gcd(numerator, denominator);
        numerator /= gcd;
        denominator /= gcd;

        if (numerator >= denominator) {
            int wholePart = numerator / denominator<=0?1:denominator;
            numerator = numerator % denominator;
            if (numerator == 0) {
                return (isNegative ? "-" : "") + wholePart;
            } else {
                return (isNegative ? "-" : "") + wholePart + " " + numerator + "/" + denominator;
            }
        }

        return (isNegative ? "-" : "") + numerator + "/" + denominator;
    }

    private String formatToScientific(double number) {
        String pattern = "0.00E0";

        DecimalFormat decimalFormat = new DecimalFormat(pattern);
        return decimalFormat.format(number);
    }



	@Override
	public ResponseDTO getNormalizeDataTypeDropdown(String type) {
		
		Map<String, Object> dataType=new HashMap<>();
		
		if(type.equals(Constants.CURRENCY)) {
          dataType.put(Constants.DATA_VALUE_DROPDOWN, currencyRepository.findAll());	
		}else if(type.equalsIgnoreCase(Constants.ACCOUNTING)) {
			dataType.put(Constants.DATA_VALUE_DROPDOWN, accountingRepository.findAll());
		}else if(type.equalsIgnoreCase(Constants.DATE)) {
			dataType.put(Constants.DATA_VALUE_DROPDOWN, dateRepository.findAll());
		}else if(type.equalsIgnoreCase(Constants.TIME)) {
			dataType.put(Constants.DATA_VALUE_DROPDOWN, timeRepository.findAll());
		}else if(type.equalsIgnoreCase(Constants.FRACTION)) {
			dataType.put(Constants.DATA_VALUE_DROPDOWN, fractionRepository.findAll());
		}else if(type.equalsIgnoreCase(Constants.SPECIAL)) {
			dataType.put(Constants.DATA_VALUE_DROPDOWN, specialRepository.findAll());
		}
		
		return new ResponseDTO(true, dataType, null);
	}

	@Override
	public ResponseDTO getNormalizeLocalLocationDropdown() {
		Map<String, Object> locationResponse=new HashMap<>();
		List<NormalizationLocalLocation> localLocation = localLocationRepository.findAll();
		locationResponse.put(Constants.LOCAL_LOCALTION, localLocation);
		
		return new ResponseDTO(false, locationResponse, null);
	}

	private String getNullString() {
		return "";
		
	}
	
	
	private boolean updateDocument(List<Map<String,Object>> listOfMap, String indexName){
        BulkRequest bulkRequest=new BulkRequest();

        for (Map<String, Object> docElastic : listOfMap) {
            UpdateRequest updateRequest = new UpdateRequest(indexName,(String) docElastic.get("id")).doc(docElastic, XContentType.JSON);
            bulkRequest.add(updateRequest);
        }
        try {
            BulkResponse bulkResponse = restHighLevelClient.bulk(bulkRequest, RequestOptions.DEFAULT);
        } catch (IOException e) {
            throw new ElasticCustomException(e,HttpStatus.BAD_REQUEST.toString(), "connection.error");
        }

        return true;
    }
	
	/**
     * This service made to get details of the normalized data.
     *
     * @Requestbody dto,
     * @return
     */
	
	@Override
	public ResponseDTO getNormalizedData(PipelineOverviewDTO pipelineOverviewDTO) {

		List<NormalizationDataResponseDTO> response = new ArrayList<>();
		Optional<NodeConfigurationDataEntity> nodeConfigurationData = nodeConfigurationRepository
				.findByNodeId(pipelineOverviewDTO.getNodeId());

		if (nodeConfigurationData.isEmpty()) {
			throw new CatsCustomException(new IllegalArgumentException("Node not exists"),
					HttpStatus.NOT_FOUND.toString(), "data.not.present");
		}
		NormalizationEntity normalization = nodeConfigurationData.get().getNormalizationEntity();
		List<HeaderMappings> headerMappings = normalization.getHeaderMappings();
		for (HeaderMappings headerMapping : headerMappings) {
			NormalizationDataResponseDTO normalizationDataResponseDTO = new NormalizationDataResponseDTO();
			normalizationDataResponseDTO.setDataType(headerMapping.getDataType());
			normalizationDataResponseDTO.setHeaderName(headerMapping.getHeaderName());
			normalizationDataResponseDTO.setMappedHeaderName(headerMapping.getMappedHeaderName());
			List<LookupSetting> lookupSetting = headerMapping.getLookupSetting();
			List<NormalizeHeaderDTO.LookupSetting> lookupSettingsForResponse = new ArrayList<>();
			for (LookupSetting lookup : lookupSetting) {
				NormalizeHeaderDTO.LookupSetting lookupSettingForResponse = new NormalizeHeaderDTO.LookupSetting();
				lookupSettingForResponse.setDefaultValue(lookup.getDefaultValue());
				lookupSettingForResponse.setLookupValue(lookup.getLookupValue());
				lookupSettingsForResponse.add(lookupSettingForResponse);
			}
			normalizationDataResponseDTO.setLookupSetting(lookupSettingsForResponse);
			response.add(normalizationDataResponseDTO);
		}

		return new ResponseDTO(true, response, null);
	}
	
	/**
	 * This service made to get all the warehouse data from elastic search.
	 *
	 * @Requestbody dto,
	 * @return
	 */
	
	@Override
	public ResponseDTO getDataWarehousePreview(DataWarehousePreviewDTO dataWarehousePreviewDTO) 
	{
		
		Optional<WarehouseIndexSetEntity> warehouseOptionalObj = warehouseIndexSetRepository.findByPipelineIdAndNodeId(dataWarehousePreviewDTO.getPipelineId(), dataWarehousePreviewDTO.getNodeId());
		if(warehouseOptionalObj.isEmpty())
		{
			throw new CatsCustomException(new IllegalArgumentException("Warehouse not exists"),
					HttpStatus.NOT_FOUND.toString(), "data.not.present");
		}
		WarehouseIndexSetEntity warehouseIndexSet = warehouseOptionalObj.get();
		HashMap<String, Object> response = indexCreationService.getAllDataByIndexName(warehouseIndexSet.getIndicesList().get(0).getIndexName(), dataWarehousePreviewDTO.getPage(), dataWarehousePreviewDTO.getSize());
		return new ResponseDTO(true, response, null);
	}
	
}
