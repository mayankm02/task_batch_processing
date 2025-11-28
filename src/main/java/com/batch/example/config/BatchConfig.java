package com.batch.example.config;

import com.batch.example.model.Product;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.batch.infrastructure.item.ItemReader;
import org.springframework.batch.infrastructure.item.ItemWriter;
import org.springframework.batch.infrastructure.item.database.builder.JdbcBatchItemWriterBuilder;
import org.springframework.batch.infrastructure.item.file.FlatFileItemReader;
import org.springframework.batch.infrastructure.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

import javax.sql.DataSource;

@Configuration
public class BatchConfig {

    @Bean
    public Job jobBean(JobRepository jobRepository, JobCompletionNotifyImpl listener, Step steps){
        return new JobBuilder("job", jobRepository)
                .listener(listener)
                .start(steps)
                .build();
    }

    @Bean
    public Step steps(JobRepository jobRepository,
                      ItemReader<Product> reader,
                      ItemProcessor<Product, Product> processor,
                      ItemWriter<Product> writer){
        return new StepBuilder("jobStep", jobRepository)
                .<Product, Product>chunk(5)
                .reader(reader)
                .processor(processor)
                .writer(writer)
                .build();
    }

//    Reader
    @Bean
    public FlatFileItemReader<Product> reader(){
        return new FlatFileItemReaderBuilder<Product>()
                .name("itemReader")
                .resource(new ClassPathResource("products.csv"))
                .delimited()
                .names("productId", "title", "description", "price", "discount", "sale")
                .linesToSkip(1)
                .targetType(Product.class)
                .build();
    }


//    Processor
    @Bean
    public ItemProcessor<Product, Product> itemProcessor(){
        return new CustomItemProcessor();
    }

//    Writer

    @Bean
    public ItemWriter<Product> itemWriter(DataSource dataSource){
        return new JdbcBatchItemWriterBuilder<Product>()
                .sql(
                        "INSERT INTO products (product_id, title, description, price, discount, discounted_price, sale, sale_price) " +
                                "VALUES (:productId, :title, :description, :price, :discount, :discounted_price, CAST(:sale AS boolean), :sale_price) " +
                                "ON CONFLICT (product_id) DO NOTHING"
                )
                .dataSource(dataSource)
                .beanMapped()
                .assertUpdates(false)
                .build();
    }

}
