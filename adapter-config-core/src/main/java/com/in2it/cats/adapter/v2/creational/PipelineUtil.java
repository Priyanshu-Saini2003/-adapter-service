package com.in2it.cats.adapter.v2.creational;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;

import com.in2it.cats.adapter.constant.Constants;
import com.in2it.cats.adapter.dto.PipelineDTO;
import com.in2it.cats.adapter.enums.ConnectionStatusEnum;
import com.in2it.cats.adapter.enums.NodeTypeEnum;
import com.in2it.cats.adapter.enums.StandardEnum;
import com.in2it.cats.adapter.exception.CatsCustomException;

public class PipelineUtil
{
    public static String getPipelineStatus(PipelineDTO pipelineDTO)
    {
        String connectionStatus= null;
        if(((String)pipelineDTO.getNodes().get(pipelineDTO.getNodes().size()-1).get(Constants.TYPE)).equalsIgnoreCase(NodeTypeEnum.WAREHOUSE.getValue()))
        {
            connectionStatus =  ConnectionStatusEnum.SAVED.getValue();
        }
        else
        {
            connectionStatus =  ConnectionStatusEnum.DRAFT.getValue();
        }
        return connectionStatus;
    }

    public static String getIndexName(Map<String, Object> sourceNode) {
        String indexName;
        try {
            Map<String, Object> customNodeProperties = (Map<String, Object>) sourceNode.get("custom_node_properties");
            Map<String, Object> properties = (Map<String, Object>) customNodeProperties.get("property");
            indexName = (String) properties.get("index_name");
        } catch (Exception e) {
            throw new CatsCustomException(e, HttpStatus.INTERNAL_SERVER_ERROR.toString(), "custom.node.properties");
        }
        return indexName;
    }

    public static String getPreviousNodeId(String currentNodeId, List<Map<String, Object>> links) {
        return links.stream()
                .filter(link -> currentNodeId.equals(String.valueOf(link.get(Constants.TO))))
                .map(link -> String.valueOf(link.get(Constants.FROM)))
                .findFirst()
                .orElse(null);
    }

    public static String createVersion(String version,String standard) {
        String[] verArr = version.split("\\.");
        Integer major = Integer.valueOf(verArr[0]);
        Integer minor = Integer.valueOf(verArr[1]);
        Integer patch = Integer.valueOf(verArr[2]);

        if (standard.equals(StandardEnum.MAJOR.getValue())) {
            major++;
        } else if (standard.equals(StandardEnum.MINOR.getValue())) {
            minor++;
        } else if (standard.equals(StandardEnum.PATCH.getValue())) {
            patch++;
        }
        StringBuilder builder = new StringBuilder();
        builder.append(major).append(".").append(minor).append(".").append(patch);
        return builder.toString();
    }


}
